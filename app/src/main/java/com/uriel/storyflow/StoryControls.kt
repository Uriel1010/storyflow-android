package com.uriel.storyflow

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun StoryProgress(count: Int, current: Int, fraction: Float, selected: Set<Int>, backward: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(3.dp).semantics { contentDescription = "Story ${current + 1} of $count" }) {
        val displayCount = if (count <= 40) count else 1
        val gap = 3.dp.toPx()
        val width = (size.width - gap * (displayCount - 1)) / displayCount
        repeat(displayCount) { i ->
            val amount = if (count > 40) fraction else when { (backward && i > current) || (!backward && i < current) -> 1f; i == current -> fraction; else -> 0f }
            val x = i * (width + gap)
            drawRoundRect(colors.onSurface.copy(alpha = .18f), Offset(x, 0f), Size(width, size.height), CornerRadius(size.height / 2))
            if (amount > 0f) drawRoundRect(if (i in selected && count <= 40) colors.secondary else colors.primary, Offset(x, 0f), Size(width * amount, size.height), CornerRadius(size.height / 2))
        }
    }
}

@Composable
fun StoryActions(current: Int, count: Int, startMs: Long, endMs: Long, kept: Boolean, selectedCount: Int, playing: Boolean, exporting: Boolean, progress: Float, canPlay: Boolean, onPrevious: () -> Unit, onNext: () -> Unit, onPlay: () -> Unit, onKeep: () -> Unit, onExport: () -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .88f)))).padding(start = 16.dp, end = 16.dp, top = 40.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Story ${(current + 1).toString().padStart(2, '0')}", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("${preciseTime(startMs)} – ${preciseTime(endMs)}", color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.labelMedium)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious, enabled = current > 0 && !exporting, colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White, disabledContentColor = Color.White.copy(alpha = .3f))) { Icon(AppIcons.Previous, "Previous story") }
            FilledIconButton(onClick = onPlay, enabled = canPlay && !exporting, shape = CircleShape, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White, contentColor = Color.Black)) { Icon(if (playing) AppIcons.Pause else AppIcons.Play, if (playing) "Pause stories" else "Play stories") }
            IconButton(onClick = onNext, enabled = current < count - 1 && !exporting, colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White, disabledContentColor = Color.White.copy(alpha = .3f))) { Icon(AppIcons.Next, "Next story") }
            Spacer(Modifier.weight(1f))
            FilterChip(selected = kept, onClick = onKeep, enabled = !exporting, modifier = Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(24.dp), label = { Text(if (kept) "Kept" else "Keep", fontWeight = FontWeight.SemiBold) }, leadingIcon = { Icon(AppIcons.Check, null, Modifier.size(18.dp)) }, colors = FilterChipDefaults.filterChipColors(containerColor = Color.Black.copy(alpha = .65f), labelColor = Color.White, iconColor = Color.White, selectedContainerColor = colors.secondary, selectedLabelColor = colors.onSecondary, selectedLeadingIconColor = colors.onSecondary))
        }
        if (exporting) {
            Surface(color = colors.surfaceContainer, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Saving your stories", style = MaterialTheme.typography.titleSmall); Text("${(progress * 100).toInt()}%", color = colors.primary) }
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    TextButton(onClick = onCancel, modifier = Modifier.align(Alignment.End)) { Text("Cancel export") }
                }
            }
        } else if (selectedCount > 0) {
            ExtendedFloatingActionButton(onClick = onExport, icon = { Icon(AppIcons.Download, null) }, text = { Text("Export $selectedCount", fontWeight = FontWeight.Bold) }, modifier = Modifier.align(Alignment.End), containerColor = colors.primary, contentColor = colors.onPrimary, shape = RoundedCornerShape(16.dp))
        } else {
            Text("Keep the stories you want to export", color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall, modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp))
        }
    }
}
