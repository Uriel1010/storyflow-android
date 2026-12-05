package com.uriel.storyflow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ExportSuccessScreen(count: Int, share: () -> Unit, review: () -> Unit, newVideo: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) { BrandMark(); Text("StoryFlow", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = colors.tertiaryContainer, modifier = Modifier.size(96.dp)) { Box(contentAlignment = Alignment.Center) { Icon(AppIcons.Check, "Export complete", Modifier.size(40.dp), tint = colors.onTertiaryContainer) } }
            Spacer(Modifier.height(28.dp))
            Text("$count ${if (count == 1) "story" else "stories"}.\nReady to share.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Text("Saved to your gallery in Movies / StoryFlow.", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
        }
        Button(onClick = share, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), shape = RoundedCornerShape(16.dp)) { Icon(AppIcons.Share, null); Spacer(Modifier.width(12.dp)); Text("Share stories", style = MaterialTheme.typography.titleMedium) }
        OutlinedButton(onClick = review, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(16.dp)) { Text("Back to clips") }
        TextButton(onClick = newVideo, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Start with another video") }
    }
}
