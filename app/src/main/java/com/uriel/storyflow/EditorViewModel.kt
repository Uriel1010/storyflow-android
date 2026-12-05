package com.uriel.storyflow

import android.app.Application
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uriel.storyflow.export.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class EditorState(
    val inputRevision: Int = 0,
    val cutRevision: Int = 0,
    val input: Uri? = null, val name: String = "", val duration: Long = 0,
    val seconds: String = "30", val range: ClosedFloatingPointRange<Float> = 0f..1f,
    val anchor: SplitAnchor = SplitAnchor.START, val offsetSeconds: String = "0",
    val loading: Boolean = false, val exporting: Boolean = false,
    val progress: Float = 0f, val outputs: List<Uri> = emptyList(), val exportedIndices: List<Int> = emptyList(), val message: String? = null,
) {
    val offsetMs get() = runCatching { offsetSeconds.toBigDecimal().movePointRight(3).longValueExact() }.getOrNull()
    val segments get() = runCatching { planSegmentsFromEdge(duration, (duration * range.start).toLong(), (duration * range.endInclusive).toLong(), seconds.toInt(), anchor, requireNotNull(offsetMs)) }.getOrDefault(emptyList())
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class EditorViewModel(private val app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("editor", 0)
    private val mutable = MutableStateFlow(EditorState(seconds = prefs.getInt("seconds", 30).toString()))
    val state = mutable.asStateFlow()
    private var exportJob: Job? = null
    private var importJob: Job? = null
    private var pendingInput: Uri? = null
    fun close() {
        if (state.value.exporting) return
        importJob?.cancel()
        prefs.edit().remove("input").apply()
        mutable.update { EditorState(seconds = it.seconds) }
    }
    fun select(uri: Uri) {
        if (mutable.value.exporting) {
            pendingInput = uri
            mutable.update { it.copy(message = "Shared video received. It will open after the current export.") }
            return
        }
        importJob?.cancel()
        mutable.update { it.copy(input = null, loading = true, message = null) }
        importJob = viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    val resolver = app.contentResolver
                    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "Video"
                    val duration = MediaMetadataRetriever().use { retriever ->
                        retriever.setDataSource(app, uri)
                        require(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) == "yes") { "Select a file with a video track." }
                        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0
                    }
                    require(duration > 0) { "Could not read this video's duration." }
                    name to duration
                }
                mutable.update { it.copy(inputRevision = it.inputRevision + 1, input = uri, name = data.first, duration = data.second, range = 0f..1f, offsetSeconds = "0", outputs = emptyList(), exportedIndices = emptyList(), loading = false) }
                if (app.contentResolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }) prefs.edit().putString("input", uri.toString()).apply()
                else prefs.edit().remove("input").apply()
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { mutable.update { it.copy(loading = false, message = e.message ?: "Could not open video.") } }
        }
    }
    fun seconds(value: String) {
        if (state.value.exporting) return
        if (value.length <= 5 && value.all(Char::isDigit)) {
            mutable.update { it.copy(seconds = value, outputs = emptyList()) }
            value.toIntOrNull()?.takeIf { it > 0 }?.let { prefs.edit().putInt("seconds", it).apply() }
        }
    }
    fun range(value: ClosedFloatingPointRange<Float>) { if (!state.value.exporting) mutable.update { it.copy(range = value, outputs = emptyList()) } }
    fun cutSettings(seconds: String, anchor: SplitAnchor, offset: String) {
        if (state.value.exporting) return
        val next = state.value.copy(cutRevision = state.value.cutRevision + 1, seconds = seconds, anchor = anchor, offsetSeconds = offset.replace(',', '.'), outputs = emptyList(), exportedIndices = emptyList())
        if (next.segments.isEmpty()) { mutable.update { it.copy(message = "Choose a positive clip length and an offset shorter than the selected range (up to 3 decimals).") }; return }
        mutable.value = next
        prefs.edit().putInt("seconds", seconds.toInt()).apply()
    }
    fun dismiss() { mutable.update { it.copy(message = null) } }
    fun cancel() { exportJob?.cancel() }
    fun export(indices: Set<Int>? = null) {
        val snapshot = state.value
        val uri = snapshot.input ?: return
        val allSegments = snapshot.segments
        val chosen = (indices ?: allSegments.indices.toSet()).filter { it in allSegments.indices }.sorted()
        val segments = chosen.map(allSegments::get)
        if (snapshot.exporting || segments.isEmpty()) return
        mutable.update { it.copy(exporting = true, progress = 0f, outputs = emptyList(), message = null) }
        exportJob = viewModelScope.launch {
            try {
                val outputs = VideoExporter.export(getApplication(), uri, segments) { value -> mutable.update { it.copy(progress = value) } }
                mutable.update { it.copy(outputs = outputs, exportedIndices = chosen) }
            } catch (e: CancellationException) {
                mutable.update { it.copy(message = "Export cancelled. Partial clips were removed.") }
                throw e
            } catch (e: Exception) { mutable.update { it.copy(message = "Export failed: ${e.localizedMessage ?: "Unsupported video or insufficient storage"}") } }
            finally {
                mutable.update { it.copy(exporting = false) }
                pendingInput?.let { next -> pendingInput = null; select(next) }
            }
        }
    }
}
