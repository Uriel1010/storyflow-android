package com.uriel.storyflow

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun WelcomeScreen(loading: Boolean, choose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BrandMark()
            Text("StoryFlow", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Text("Long video.\nStory ready.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text("Watch the cuts. Keep your favorites.\nShare them in a tap.", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(20.dp)).background(colors.secondaryContainer), contentAlignment = Alignment.Center) {
            Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(colors.primary, colors.secondary, colors.tertiary).forEachIndexed { i, color ->
                    Box(Modifier.weight(1f).fillMaxHeight(if (i == 1) .85f else .72f).heightIn(max = 170.dp).clip(RoundedCornerShape(12.dp)).background(color), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Canvas(Modifier.size(26.dp)) { val path = Path().apply { moveTo(size.width * .2f, 0f); lineTo(size.width, size.height / 2); lineTo(size.width * .2f, size.height); close() }; drawPath(path, colors.surface) }
                            Text("0${i + 1}", style = MaterialTheme.typography.titleMedium, color = colors.surface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = choose, enabled = !loading, modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp), shape = RoundedCornerShape(16.dp)) {
                if (loading) { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp); Spacer(Modifier.width(10.dp)) }
                if (!loading) { Icon(AppIcons.Add, null); Spacer(Modifier.width(12.dp)) }
                Text(if (loading) "Opening your video…" else "Choose a video", style = MaterialTheme.typography.titleMedium)
            }
            Text("No watermark. No uploads. Just your stories.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        HorizontalDivider(color = colors.outlineVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) { Text("Your length", fontWeight = FontWeight.SemiBold); Text("15s, 30s, 60s or custom", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) { Text("Your device", fontWeight = FontWeight.SemiBold); Text("Export straight to your gallery", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
        }
    }
}

@Composable
fun BrandMark() {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.size(28.dp)) {
        drawRoundRect(colors.primary, size = androidx.compose.ui.geometry.Size(size.width * .3f, size.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f))
        drawRoundRect(colors.secondary, topLeft = androidx.compose.ui.geometry.Offset(size.width * .4f, size.height * .15f), size = androidx.compose.ui.geometry.Size(size.width * .24f, size.height * .7f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f))
        drawRoundRect(colors.tertiary, topLeft = androidx.compose.ui.geometry.Offset(size.width * .74f, size.height * .3f), size = androidx.compose.ui.geometry.Size(size.width * .24f, size.height * .4f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f))
    }
}
