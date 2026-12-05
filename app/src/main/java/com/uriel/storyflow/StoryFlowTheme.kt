package com.uriel.storyflow

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Night = darkColorScheme(
    primary = Color(0xFFFF7768), onPrimary = Color(0xFF320C0A),
    primaryContainer = Color(0xFF5C2725), onPrimaryContainer = Color(0xFFFFD8D3),
    secondary = Color(0xFFCAB4FF), onSecondary = Color(0xFF291348),
    secondaryContainer = Color(0xFF342747), onSecondaryContainer = Color(0xFFECDDFF),
    tertiary = Color(0xFF94E5CA), onTertiary = Color(0xFF08382B),
    tertiaryContainer = Color(0xFF1D4237), onTertiaryContainer = Color(0xFFB9F9E3),
    surface = Color(0xFF100E13), onSurface = Color(0xFFF6F0F7),
    surfaceContainer = Color(0xFF1D1923), surfaceContainerHighest = Color(0xFF302A37),
    onSurfaceVariant = Color(0xFFC3B9CB), outline = Color(0xFF95899F), outlineVariant = Color(0xFF3E3647),
    background = Color(0xFF100E13), onBackground = Color(0xFFF6F0F7),
)
private val Day = lightColorScheme(
    primary = Color(0xFFAB3026), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD4), onPrimaryContainer = Color(0xFF4C120C),
    secondary = Color(0xFF69449C), onSecondary = Color.White,
    secondaryContainer = Color(0xFFECDDFF), onSecondaryContainer = Color(0xFF2D1747),
    tertiary = Color(0xFF216B54), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFB9F2DB), onTertiaryContainer = Color(0xFF063729),
    surface = Color(0xFFFFF8FC), onSurface = Color(0xFF241C29),
    surfaceContainer = Color(0xFFF2E9F2), surfaceContainerHighest = Color(0xFFE6DCE9),
    onSurfaceVariant = Color(0xFF594E60), outline = Color(0xFF807286), outlineVariant = Color(0xFFD3C6D8),
    background = Color(0xFFFFF8FC), onBackground = Color(0xFF241C29),
)

@Composable
fun StoryFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Night else Day, content = content)
}
