package com.uriel.storyflow

import android.net.Uri
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay

/** Native fitted video with controls measured by the panel, never by the video's width. */
@Composable
fun PreviewPanel(
    uri: Uri,
    durationMs: Long,
    exporting: Boolean,
    modifier: Modifier = Modifier,
) {
    key(uri) {
        PreviewContent(uri, durationMs, exporting, modifier)
    }
}

@Composable
private fun PreviewContent(uri: Uri, durationMs: Long, exporting: Boolean, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val video = remember { VideoView(context) }
    var prepared by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var previewError by remember { mutableStateOf(false) }
    var positionMs by remember { mutableIntStateOf(0) }
    var actualDurationMs by remember { mutableIntStateOf(0) }
    var dragging by remember { mutableStateOf(false) }
    var seekPosition by remember { mutableFloatStateOf(0f) }
    val exportingNow by rememberUpdatedState(exporting)
    // VideoView seeks in Int milliseconds, even when source metadata is Long.
    val playableDuration = (actualDurationMs.toLong().takeIf { it > 0 } ?: durationMs)
        .coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
    val controlsEnabled = prepared && !previewError && !exporting && playableDuration > 0

    DisposableEffect(video, lifecycleOwner) {
        video.setOnPreparedListener { player ->
            actualDurationMs = player.duration.coerceAtLeast(0)
            prepared = true
            playing = false
            video.seekTo(1)
            if (exportingNow) video.pause()
        }
        video.setOnCompletionListener {
            playing = false
            positionMs = actualDurationMs.coerceAtLeast(0)
        }
        video.setOnErrorListener { _, _, _ ->
            playing = false
            prepared = false
            previewError = true
            true // Handle inline rather than showing the native modal error dialog.
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                video.pause()
                playing = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        video.setVideoURI(uri)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            video.setOnPreparedListener(null)
            video.setOnCompletionListener(null)
            video.setOnErrorListener(null)
            video.stopPlayback()
        }
    }

    LaunchedEffect(exporting) {
        if (exporting) {
            video.pause()
            playing = false
        }
    }
    LaunchedEffect(video, prepared) {
        while (prepared) {
            if (!dragging) positionMs = video.currentPosition.coerceAtLeast(0)
            playing = video.isPlaying
            delay(250)
        }
    }

    Column(modifier = modifier.background(Color.Black)) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            AndroidView(
                factory = { nativeContext ->
                    FrameLayout(nativeContext).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        addView(video, FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            Gravity.CENTER,
                        ))
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
            if (!prepared && !previewError) {
                CircularProgressIndicator(Modifier.size(28.dp), color = MaterialTheme.colorScheme.primary)
            }
            if (previewError) {
                Text(
                    "Preview unavailable for this video.",
                    modifier = Modifier.padding(20.dp),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                enabled = controlsEnabled,
                onClick = {
                    if (video.isPlaying) {
                        video.pause()
                        playing = false
                    } else {
                        if (positionMs >= playableDuration - 100) video.seekTo(0)
                        video.start()
                        playing = true
                    }
                },
                modifier = Modifier.semantics {
                    contentDescription = if (playing) "Pause video" else "Play video"
                },
            ) {
                val iconColor = MaterialTheme.colorScheme.onSurface
                    .copy(alpha = if (controlsEnabled) 1f else .38f)
                Canvas(Modifier.size(22.dp)) {
                    if (playing) {
                        drawRect(iconColor, Offset(size.width * .2f, size.height * .15f),
                            Size(size.width * .2f, size.height * .7f))
                        drawRect(iconColor, Offset(size.width * .6f, size.height * .15f),
                            Size(size.width * .2f, size.height * .7f))
                    } else {
                        drawPath(Path().apply {
                            moveTo(size.width * .25f, size.height * .12f)
                            lineTo(size.width * .85f, size.height * .5f)
                            lineTo(size.width * .25f, size.height * .88f)
                            close()
                        }, iconColor)
                    }
                }
            }
            Slider(
                value = (if (dragging) seekPosition else positionMs.toFloat())
                    .coerceIn(0f, playableDuration.coerceAtLeast(1).toFloat()),
                onValueChange = {
                    dragging = true
                    seekPosition = it
                },
                onValueChangeFinished = {
                    val target = seekPosition.toInt().coerceIn(0, playableDuration)
                    video.seekTo(target)
                    positionMs = target
                    dragging = false
                },
                enabled = controlsEnabled,
                valueRange = 0f..playableDuration.coerceAtLeast(1).toFloat(),
                modifier = Modifier.weight(1f).semantics { contentDescription = "Video position" },
            )
            Text(
                "${previewTime(if (dragging) seekPosition.toInt() else positionMs)} / ${previewTime(playableDuration)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

private fun previewTime(milliseconds: Int): String {
    val seconds = milliseconds.coerceAtLeast(0) / 1_000
    return "${(seconds / 60).toString().padStart(2, '0')}:${(seconds % 60).toString().padStart(2, '0')}"
}
