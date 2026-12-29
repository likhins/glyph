package dev.glyph.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import kotlin.math.ceil
import kotlin.math.floor

internal fun DrawScope.drawRuler(
    position: Double,
    step: Double,
    range: ClosedFloatingPointRange<Double>,
    majorEvery: Int,
    spacing: Float,
    tickColor: Color,
    needleColor: Color,
    measurer: TextMeasurer,
    labelStyle: TextStyle,
) {
    val center = size.width / 2f
    val half = center / spacing
    val first = ceil(maxOf(position - half, range.start / step)).toLong()
    val last = floor(minOf(position + half, range.endInclusive / step)).toLong()
    val hairline = 1.dp.toPx()

    for (i in first..last) {
        val x = center + ((i - position) * spacing).toFloat()
        val major = i % majorEvery == 0L
        val height = if (major) 24.dp.toPx() else 12.dp.toPx()
        drawLine(tickColor, Offset(x, 0f), Offset(x, height), hairline)
        if (major) {
            val text = BigDecimal.valueOf(step).multiply(BigDecimal.valueOf(i))
                .stripTrailingZeros().toPlainString()
            val layout = measurer.measure(text, labelStyle)
            drawText(layout, topLeft = Offset(x - layout.size.width / 2f, 30.dp.toPx()))
        }
    }
    drawLine(needleColor, Offset(center, 0f), Offset(center, size.height), 2.dp.toPx())
}
