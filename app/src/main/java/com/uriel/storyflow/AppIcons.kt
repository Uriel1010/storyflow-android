package com.uriel.storyflow

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** One 24-unit, rounded-stroke vocabulary for the native controls. */
object AppIcons {
    private fun icon(name: String, draw: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round, pathBuilder = draw)
    }.build()
    val Tune = icon("Edit timing") { moveTo(4f,7f); lineTo(20f,7f); moveTo(4f,17f); lineTo(20f,17f); moveTo(8f,4f); lineTo(8f,10f); moveTo(16f,14f); lineTo(16f,20f) }
    val Play = icon("Play") { moveTo(8f,5f); lineTo(19f,12f); lineTo(8f,19f); close() }
    val Pause = icon("Pause") { moveTo(8f,5f); lineTo(8f,19f); moveTo(16f,5f); lineTo(16f,19f) }
    val Previous = icon("Previous story") { moveTo(6f,5f); lineTo(6f,19f); moveTo(18f,5f); lineTo(9f,12f); lineTo(18f,19f); close() }
    val Next = icon("Next story") { moveTo(18f,5f); lineTo(18f,19f); moveTo(6f,5f); lineTo(15f,12f); lineTo(6f,19f); close() }
    val Check = icon("Check") { moveTo(5f,12f); lineTo(10f,17f); lineTo(20f,7f) }
    val Download = icon("Export") { moveTo(12f,3f); lineTo(12f,15f); moveTo(7f,10f); lineTo(12f,15f); lineTo(17f,10f); moveTo(4f,16f); lineTo(4f,21f); lineTo(20f,21f); lineTo(20f,16f) }
    val Share = icon("Share") { moveTo(12f,16f); lineTo(12f,3f); moveTo(7f,8f); lineTo(12f,3f); lineTo(17f,8f); moveTo(5f,13f); lineTo(5f,21f); lineTo(19f,21f); lineTo(19f,13f) }
    val Add = icon("Add video") { moveTo(12f,5f); lineTo(12f,19f); moveTo(5f,12f); lineTo(19f,12f) }
    val Back = icon("Back") { moveTo(14f,5f); lineTo(7f,12f); lineTo(14f,19f) }
    val List = icon("Clip list") { moveTo(8f,6f); lineTo(20f,6f); moveTo(8f,12f); lineTo(20f,12f); moveTo(8f,18f); lineTo(20f,18f); moveTo(4f,6f); lineTo(4.1f,6f); moveTo(4f,12f); lineTo(4.1f,12f); moveTo(4f,18f); lineTo(4.1f,18f) }
}
