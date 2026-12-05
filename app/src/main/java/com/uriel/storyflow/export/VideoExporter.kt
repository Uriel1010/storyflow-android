package com.uriel.storyflow.export

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.Looper
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/** Local H.264/AAC MP4 export; no network, watermark or external executable. */
@UnstableApi
object VideoExporter {
    /**
     * All Transformer calls and progress callbacks run on Main; file copies run on IO.
     * Cancelling the calling coroutine cancels the current codec operation and rolls
     * back this batch's MediaStore entries. Process death cannot run this cleanup.
     */
    suspend fun export(
        context: Context,
        input: Uri,
        segments: List<ExportSegment>,
        onProgress: (Float) -> Unit,
    ): List<Uri> {
        require(segments.isNotEmpty() && segments.size <= 10_000) { "Choose between 1 and 10,000 clips." }
        require(segments.all { it.startMs >= 0 && it.endMs > it.startMs }) { "Invalid clip range." }
        val appContext = context.applicationContext
        val resolver = appContext.contentResolver
        val entries = mutableListOf<Uri>()
        var workspace: File? = null
        var committed = false
        val batchName = "StoryFlow_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        try {
            withContext(Dispatchers.IO) {
                workspace = File(appContext.cacheDir, batchName).also {
                    if (!it.mkdirs()) throw IOException("Cannot create temporary export folder.")
                }
            }
            withContext(Dispatchers.Main.immediate) { onProgress(0f) }
            for ((index, segment) in segments.withIndex()) {
                currentCoroutineContext().ensureActive()
                val output = File(checkNotNull(workspace), "clip.mp4")
                transformClip(appContext, input, segment, output) { clipProgress ->
                    // Reserve the final 5% of each clip for copying into the gallery.
                    onProgress((index + clipProgress * .95f) / segments.size)
                }
                withContext(Dispatchers.IO) {
                    currentCoroutineContext().ensureActive()
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, "${batchName}_${(index + 1).toString().padStart(3, '0')}.mp4")
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/StoryFlow")
                        put(MediaStore.Video.Media.IS_PENDING, 1)
                    }
                    val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IOException("Cannot create a gallery entry. Check available storage.")
                    entries.add(uri) // Track before copying, including failures and cancellation.
                    val destination = resolver.openOutputStream(uri, "w")
                        ?: throw IOException("Cannot open gallery output.")
                    destination.use { sink ->
                        output.inputStream().use { source ->
                            val buffer = ByteArray(128 * 1024)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val read = source.read(buffer)
                                if (read < 0) break
                                sink.write(buffer, 0, read)
                            }
                        }
                    }
                    if (!output.delete()) throw IOException("Cannot clean temporary clip.")
                }
                withContext(Dispatchers.Main.immediate) { onProgress((index + 1f) / segments.size) }
            }
            // Keep all clips private/pending until every transformation and copy succeeds.
            withContext(Dispatchers.IO) {
                for (uri in entries) {
                    currentCoroutineContext().ensureActive()
                    val published = resolver.update(uri, ContentValues().apply {
                        put(MediaStore.Video.Media.IS_PENDING, 0)
                    }, null, null)
                    if (published != 1) throw IOException("Cannot publish exported clip.")
                }
            }
            currentCoroutineContext().ensureActive()
            committed = true
            return entries.toList()
        } finally {
            withContext(NonCancellable + Dispatchers.IO) {
                if (!committed) entries.forEach { uri ->
                    // Best-effort rollback also covers entries published before a later failure.
                    runCatching { resolver.delete(uri, null, null) }
                }
                workspace?.deleteRecursively()
            }
        }
    }

    private suspend fun transformClip(
        context: Context,
        input: Uri,
        segment: ExportSegment,
        output: File,
        onProgress: (Float) -> Unit,
    ) = withContext(Dispatchers.Main.immediate) {
        coroutineScope {
            var transformer: Transformer? = null
            val holder = ProgressHolder()
            val polling = launch {
                while (true) {
                    transformer?.let {
                        if (it.getProgress(holder) == Transformer.PROGRESS_STATE_AVAILABLE) {
                            onProgress(holder.progress.coerceIn(0, 100) / 100f)
                        }
                    }
                    delay(200)
                }
            }
            try {
                suspendCancellableCoroutine<Unit> { continuation ->
                    val listener = object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                            if (continuation.isActive) continuation.resume(Unit)
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException,
                        ) {
                            if (continuation.isActive) continuation.resumeWithException(exportException)
                        }
                    }
                    val mediaItem = MediaItem.Builder()
                        .setUri(input)
                        .setClippingConfiguration(MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(segment.startMs)
                            .setEndPositionMs(segment.endMs)
                            .build())
                        .build()
                    val instance = Transformer.Builder(context)
                        .setLooper(Looper.getMainLooper())
                        .setVideoMimeType(MimeTypes.VIDEO_H264)
                        .setAudioMimeType(MimeTypes.AUDIO_AAC)
                        .addListener(listener)
                        .build()
                    transformer = instance
                    instance.start(EditedMediaItem.Builder(mediaItem).build(), output.absolutePath)
                }
            } finally {
                // This block stays on Main even when continuation is cancelled elsewhere.
                polling.cancel()
                transformer?.cancel()
            }
        }
    }
}
