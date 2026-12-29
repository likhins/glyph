package dev.glyph.domain.export

import dev.glyph.domain.ratio.RatioSheet
import dev.glyph.domain.ratio.RatioSolver
import java.math.BigDecimal
import java.math.RoundingMode

object MarkdownExport {
    fun ratio(title: String, sheet: RatioSheet, names: Map<String, String>): String = buildString {
        appendLine("## ${clean(title)}")
        appendLine()
        appendLine("| Item | Amount | Change | Anchor |")
        appendLine("|---|---:|---:|:---:|")
        sheet.items.forEach {
            val amount = number(RatioSolver.roundToStep(it.value, it.step))
            val delta = RatioSolver.deltaPercent(it)?.let { d -> "${number(d, 1)}%" } ?: "-"
            val anchor = if (it.id == sheet.anchorId) "locked" else ""
            appendLine("| ${clean(names[it.id].orEmpty())} | $amount | $delta | $anchor |")
        }
    }

    fun frame(title: String, width: Double, ratioW: Double, ratioH: Double): String = buildString {
        appendLine("## ${clean(title)}")
        appendLine()
        appendLine("- Width: ${number(width)}")
        appendLine("- Height: ${number(width * ratioH / ratioW)}")
        appendLine("- Ratio: ${number(ratioW)}:${number(ratioH)}")
    }

    private fun clean(text: String) = text.replace("|", "\\|").replace("\n", " ")

    private fun number(x: Double, places: Int = 3): String = BigDecimal.valueOf(x)
        .setScale(places, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
}
