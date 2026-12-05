package com.uriel.storyflow

import android.net.Uri
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.uriel.storyflow.export.ExportSegment
import kotlinx.coroutines.delay

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun StoryReviewScreen(
    uri: Uri,
    parts: List<ExportSegment>,
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
    onClose: () -> Unit,
    onExport: () -> Unit,
    exporting: Boolean,
    progress: Float,
    onCancel: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onList: (() -> Unit)? = null,
    pausedForSettings: Boolean = false,
    reviewBackward: Boolean = false,
) {
    BackHandler(enabled = !exporting, onBack = onClose)
    if (parts.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Text("No clips to review", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onClose) { Text("Back to editor") }
        }
        return
    }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val player = remember(context, uri, parts) { ExoPlayer.Builder(context).build() }
    var current by rememberSaveable(uri.toString(), parts.size, parts.first().startMs, parts.last().endMs, reviewBackward) { mutableIntStateOf(if (reviewBackward) parts.lastIndex else 0) }
    var playing by remember(player) { mutableStateOf(false) }
    var playRequested by remember(player) { mutableStateOf(true) }
    var fraction by remember(player) { mutableFloatStateOf(0f) }
    var videoAspect by remember(player) { mutableFloatStateOf(9f / 16f) }
    var error by remember(player) { mutableStateOf<String?>(null) }
    var resumeAfterSettings by remember(player) { mutableStateOf(false) }
    val exportingNow by rememberUpdatedState(exporting)
    val backwardsNow by rememberUpdatedState(reviewBackward)
    val selectedCount = selected.count { it in parts.indices }

    DisposableEffect(player, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoAspect = (videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height)
                        .coerceIn(.1f, 10f)
                }
            }
            override fun onPlayerError(playbackError: PlaybackException) {
                error = "This clip cannot be previewed on this device."
                playRequested = false
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED && !exportingNow) {
                    fraction = 1f
                    if (backwardsNow && current > 0 && playRequested) current--
                    else if (!backwardsNow && current < parts.lastIndex && playRequested) current++
                    else playRequested = false
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                resumeAfterSettings = false
                playRequested = false
                player.pause()
            }
        }
        player.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
            player.release()
        }
    }
    LaunchedEffect(player, current) {
        error = null
        fraction = 0f
        val part = parts[current]
        player.setMediaItem(MediaItem.Builder().setUri(uri)
            .setClippingConfiguration(MediaItem.ClippingConfiguration.Builder()
                .setStartPositionMs(part.startMs).setEndPositionMs(part.endMs).build())
            .build())
        player.prepare()
        player.playWhenReady = playRequested && !exporting
    }
    LaunchedEffect(player, exporting) {
        if (exporting) {
            playRequested = false
            player.pause()
        }
    }
    LaunchedEffect(player, pausedForSettings) {
        if (pausedForSettings) {
            resumeAfterSettings = playRequested || player.playWhenReady
            playRequested = false
            player.pause()
        } else if (resumeAfterSettings && !exporting && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            resumeAfterSettings = false
            playRequested = true
            player.play()
        }
    }
    LaunchedEffect(player, current) {
        while (true) {
            val length = parts[current].endMs - parts[current].startMs
            fraction = (player.currentPosition.toFloat() / length.coerceAtLeast(1)).coerceIn(0f, 1f)
            delay(100)
        }
    }

    fun moveTo(index: Int) {
        if (!exporting && index in parts.indices) {
            playRequested = true
            if (index == current) {
                player.seekTo(0)
                player.play()
            } else current = index
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onEdit ?: onClose, enabled = !exporting) { androidx.compose.material3.Icon(AppIcons.Tune, null, Modifier.size(20.dp)); Spacer(Modifier.size(8.dp)); Text("Edit") }
            Text("${current + 1} / ${parts.size}", Modifier.weight(1f).padding(start = 12.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground)
            Text("$selectedCount kept", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            if (onList != null) androidx.compose.material3.IconButton(onClick = onList, enabled = !exporting) { androidx.compose.material3.Icon(AppIcons.List, "All clips") }
        }
        StoryProgress(parts.size, current, fraction, selected, reviewBackward)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().background(Color.Black),
            contentAlignment = Alignment.Center) {
            val fitted = if (maxWidth / maxHeight > videoAspect) {
                Modifier.fillMaxHeight().aspectRatio(videoAspect)
            } else Modifier.fillMaxWidth().aspectRatio(videoAspect)
            // AndroidView's factory is otherwise retained when the cut plan creates a new player.
            // Recreate its texture with the player so decoded frames reach the visible surface.
            key(player) {
                AndroidView(factory = { nativeContext ->
                    TextureView(nativeContext).also { player.setVideoTextureView(it) }
                }, modifier = fitted)
            }
            // Full-height invisible zones belong to the panel, never the fitted texture.
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight()
                    .clickable(enabled = !exporting, onClickLabel = "Previous clip") {
                        moveTo((current - 1).coerceAtLeast(0))
                    })
                Box(Modifier.weight(1f).fillMaxHeight()
                    .clickable(enabled = !exporting, onClickLabel = "Next clip") {
                        if (current < parts.lastIndex) moveTo(current + 1)
                        else { player.pause(); playRequested = false }
                    })
            }
            error?.let {
                Text(it, Modifier.background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp), color = MaterialTheme.colorScheme.onSurface)
            }
            StoryActions(current, parts.size, parts[current].startMs, parts[current].endMs, current in selected, selectedCount, playing, exporting, progress, error == null,
                onPrevious = { moveTo(current - 1) }, onNext = { moveTo(current + 1) },
                onPlay = { if (player.isPlaying) { player.pause(); playRequested = false } else { if (player.playbackState == Player.STATE_ENDED) player.seekTo(0); playRequested = true; player.play() } },
                onKeep = { onToggle(current) }, onExport = onExport, onCancel = onCancel, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}
