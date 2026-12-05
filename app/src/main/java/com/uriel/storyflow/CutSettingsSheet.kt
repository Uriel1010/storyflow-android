package com.uriel.storyflow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.uriel.storyflow.export.SplitAnchor
import com.uriel.storyflow.export.planSegmentsFromEdge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CutSettingsSheet(state: EditorState, dismiss: () -> Unit, apply: (String, SplitAnchor, String) -> Unit) {
    var length by rememberSaveable { mutableStateOf(state.seconds) }
    var offset by rememberSaveable { mutableStateOf(state.offsetSeconds) }
    var edge by rememberSaveable { mutableStateOf(state.anchor) }
    val offsetMs = runCatching { offset.replace(',', '.').toBigDecimal().movePointRight(3).longValueExact() }.getOrNull()
    val start = (state.duration * state.range.start).toLong()
    val end = (state.duration * state.range.endInclusive).toLong()
    val parts = runCatching { planSegmentsFromEdge(state.duration, start, end, length.toInt(), edge, requireNotNull(offsetMs)) }.getOrDefault(emptyList())
    ModalBottomSheet(onDismissRequest = dismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Where should the cut start?", style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = edge == SplitAnchor.START, onClick = { edge = SplitAnchor.START }, label = { Text("From start") })
                FilterChip(selected = edge == SplitAnchor.END, onClick = { edge = SplitAnchor.END }, label = { Text("From end") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = offset, onValueChange = { if (it.length <= 12 && it.all { c -> c.isDigit() || c == '.' || c == ',' }) offset = it }, label = { Text("Offset (seconds)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), isError = offsetMs == null || offsetMs < 0 || offsetMs >= end - start)
                OutlinedTextField(value = length, onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) length = it }, label = { Text("Clip length (s)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), isError = length.toIntOrNull()?.let { it > 0 } != true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 60).forEach { seconds -> FilterChip(selected = length == seconds.toString(), onClick = { length = seconds.toString() }, label = { Text("${seconds}s") }) }
            }
            if (parts.isNotEmpty()) {
                val point = if (edge == SplitAnchor.START) parts.first().startMs else parts.last().endMs
                Text("Start at ${preciseTime(point)} · ${if (edge == SplitAnchor.START) "move forward" else "move backward"}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                Text("Skip ${offset.replace(',', '.')}s at the ${if (edge == SplitAnchor.START) "beginning" else "end"}. ${parts.size} clips in the remaining range.", style = MaterialTheme.typography.bodySmall)
            } else Text("Enter an offset shorter than the video range and a positive clip length. Use up to 3 decimal places.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(onClick = { apply(length, edge, offset); dismiss() }, enabled = parts.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = RoundedCornerShape(16.dp)) { Text("Preview from here") }
        }
    }
}
