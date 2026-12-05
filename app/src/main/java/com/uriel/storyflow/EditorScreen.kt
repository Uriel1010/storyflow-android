package com.uriel.storyflow

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.uriel.storyflow.export.SplitAnchor

/** One primary story surface; settings and the optional list never change the cut plan implicitly. */
@Composable
fun EditorScreen(s: EditorState, choose: () -> Unit, cutSettings: (String, SplitAnchor, String) -> Unit, export: () -> Unit, exportSelected: (Set<Int>) -> Unit, cancel: () -> Unit, close: () -> Unit, share: (List<Uri>) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val parts = remember(s.duration, s.range, s.seconds, s.anchor, s.offsetSeconds) { s.segments }
    var stories by rememberSaveable { mutableStateOf(true) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var success by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable(s.seconds, s.range.start, s.range.endInclusive, s.anchor, s.offsetSeconds) { mutableStateOf(emptySet<Int>()) }
    val busy = s.loading || s.exporting
    LaunchedEffect(s.outputs) { if (s.outputs.isNotEmpty()) { stories = false; success = true; selected = emptySet() } }

    if (success && s.outputs.isNotEmpty()) {
        BackHandler { success = false }
        ExportSuccessScreen(s.outputs.size, { share(s.outputs) }, { success = false }, choose)
        return
    }
    if (stories && parts.isNotEmpty()) {
        // Applying even unchanged settings is an explicit request to preview from the chosen edge.
        key(s.cutRevision) {
            StoryReviewScreen(s.input!!, parts, selected,
                onToggle = { i -> selected = if (i in selected) selected - i else selected + i },
                onClose = close, onExport = { exportSelected(selected) }, exporting = s.exporting, progress = s.progress, onCancel = cancel,
                onEdit = { settings = true }, onList = { stories = false }, pausedForSettings = settings, reviewBackward = s.anchor == SplitAnchor.END)
        }
    } else {
        BackHandler(enabled = !s.exporting) { stories = true }
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { stories = true }, enabled = !busy) { Icon(AppIcons.Back, "Back to stories") }
                Column(Modifier.weight(1f)) {
                    Text("Your clips", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(s.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                IconButton(onClick = choose, enabled = !busy) { Icon(AppIcons.Add, "Choose another video") }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { settings = true }, enabled = !busy) { Icon(AppIcons.Tune, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Cut settings") }
                TextButton(onClick = { selected = if (selected.size == parts.size) emptySet() else parts.indices.toSet() }, enabled = !busy) { Text(if (selected.size == parts.size) "Clear selection" else "Select all") }
            }
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 20.dp)) {
                itemsIndexed(parts, key = { index, part -> "$index-${part.startMs}-${part.endMs}" }) { index, part ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Checkbox(checked = index in selected, onCheckedChange = { selected = if (index in selected) selected - index else selected + index }, enabled = !busy, modifier = Modifier.semantics { contentDescription = "Keep story ${index + 1}" })
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Story ${(index + 1).toString().padStart(2, '0')}", style = MaterialTheme.typography.titleSmall)
                            Text("${preciseTime(part.startMs)} – ${preciseTime(part.endMs)}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        if (index in s.exportedIndices && s.outputs.size == s.exportedIndices.size) IconButton(onClick = { share(listOf(s.outputs[s.exportedIndices.indexOf(index)])) }) { Icon(AppIcons.Share, "Share story ${index + 1}") }
                        else Text("${(part.endMs - part.startMs) / 1000f}s", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                }
            }
            Surface(color = colors.surfaceContainer) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (s.exporting) {
                        Text("Saving your stories · ${(s.progress * 100).toInt()}%")
                        LinearProgressIndicator(progress = { s.progress }, modifier = Modifier.fillMaxWidth())
                        TextButton(onClick = cancel, modifier = Modifier.align(Alignment.End)) { Text("Cancel export") }
                    } else {
                        Button(onClick = { if (selected.isNotEmpty()) exportSelected(selected) else if (s.outputs.isNotEmpty()) share(s.outputs) else stories = true }, enabled = parts.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = RoundedCornerShape(16.dp)) {
                            Text(if (selected.isNotEmpty()) "Export ${selected.size} selected" else if (s.outputs.isNotEmpty()) "Share ${s.outputs.size} stories" else "Review stories")
                        }
                        if (selected.isEmpty() && s.outputs.isEmpty()) TextButton(onClick = export, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Export all ${parts.size}") }
                    }
                }
            }
        }
    }
    if (settings) CutSettingsSheet(s, { settings = false }) { length, edge, offset -> cutSettings(length, edge, offset); stories = true }
}
