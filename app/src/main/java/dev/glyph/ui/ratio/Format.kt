package dev.glyph.ui.ratio

import dev.glyph.domain.ratio.RatioItem
import dev.glyph.domain.ratio.RatioSolver
import java.math.BigDecimal
import java.util.Locale
import kotlin.math.abs

fun formatAmount(item: RatioItem): String =
    BigDecimal.valueOf(RatioSolver.roundToStep(item.value, item.step))
        .stripTrailingZeros().toPlainString()

fun formatDelta(percent: Double): String = when {
    abs(percent) < 0.05 -> "0%"
    else -> String.format(Locale.US, "%+.1f%%", percent)
}

fun formatScale(scale: Double): String = String.format(Locale.US, "%.2fx", scale)
