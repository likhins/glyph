package dev.glyph.ui.caliper

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import dev.glyph.domain.caliper.CaliperSolver
import dev.glyph.ui.components.plain
import dev.glyph.ui.theme.GlyphTheme
import kotlin.math.ceil
import kotlin.math.floor

/** Both tracks share one x axis: A hangs from the middle line upward, B downward. */
@Composable
fun DualTrack(a: Double, factor: Double, onScrub: (Double) -> Unit, modifier: Modifier = Modifier) {
    val colors = GlyphTheme.colors
    val style = GlyphTheme.type.microLabel.copy(color = colors.onSurfaceVariant)
    val measurer = rememberTextMeasurer()
    val zoom = with(LocalDensity.current) { 8.dp.toPx() } // pixels per A unit
    val drag = rememberDraggableState { onScrub(-it.toDouble() / zoom) }

    Canvas(
        modifier.fillMaxWidth().height(140.dp).clipToBounds()
            .draggable(drag, Orientation.Horizontal),
    ) {
        val mid = size.height / 2
        val center = size.width / 2
        val line = 1.dp.toPx()

        fun track(value: Double, pxPerUnit: Double, direction: Float) {
            val step = CaliperSolver.niceStep(6.dp.toPx() / pxPerUnit)
            val spacing = step * pxPerUnit
            val position = value / step
            val first = maxOf(0.0, ceil(position - center / spacing)).toLong()
            val last = floor(position + center / spacing).toLong()
            for (i in first..last) {
                val x = center + ((i - position) * spacing).toFloat()
                val major = i % 10 == 0L
                val length = (if (major) 24.dp else 12.dp).toPx()
                drawLine(colors.onSurfaceVariant, Offset(x, mid), Offset(x, mid + direction * length), line)
                if (major) {
                    val text = measurer.measure(plain(i * step), style)
                    val y = mid + direction * 40.dp.toPx() - text.size.height / 2
                    drawText(text, topLeft = Offset(x - text.size.width / 2, y))
                }
            }
        }

        track(a, zoom.toDouble(), -1f)
        track(a * factor, zoom / factor, 1f)
        drawLine(colors.outline, Offset(0f, mid), Offset(size.width, mid), line)
        drawLine(
            if (a <= 0.0 || a >= MAX_A) colors.accentLock else colors.onBackground,
            Offset(center, 0f), Offset(center, size.height), 2.dp.toPx(),
        )
    }
}
