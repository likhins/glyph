package dev.glyph.ui.frame

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.glyph.domain.aspect.AspectSolver
import dev.glyph.domain.aspect.Dimensions
import dev.glyph.ui.theme.GlyphTheme

@Composable
fun FrameCanvas(ratioW: Double, ratioH: Double, modifier: Modifier = Modifier) {
    val colors = GlyphTheme.colors
    Canvas(modifier) {
        val arm = 8.dp.toPx()
        val line = 1.dp.toPx()
        val box = AspectSolver.fit(
            Dimensions(ratioW, ratioH),
            Dimensions((size.width - 2 * arm).toDouble(), (size.height - 2 * arm).toDouble()),
        ) ?: return@Canvas
        val w = box.width.toFloat()
        val h = box.height.toFloat()
        val left = (size.width - w) / 2
        val top = (size.height - h) / 2

        drawRect(colors.surface, Offset(left, top), Size(w, h))
        drawRect(colors.onBackground, Offset(left, top), Size(w, h), style = Stroke(line))
        drawLine(colors.outline, Offset(left, top + h), Offset(left + w, top), line)
        // Safe margin: 5% inset on every side.
        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        drawRect(
            colors.onSurfaceVariant, Offset(left + w * 0.05f, top + h * 0.05f),
            Size(w * 0.9f, h * 0.9f), style = Stroke(line, pathEffect = dash),
        )
        for (x in listOf(left, left + w)) for (y in listOf(top, top + h)) {
            drawLine(colors.onBackground, Offset(x - arm, y), Offset(x + arm, y), line)
            drawLine(colors.onBackground, Offset(x, y - arm), Offset(x, y + arm), line)
        }
    }
}
