package dev.glyph.domain.ratio

import java.math.BigDecimal
import java.math.RoundingMode

/** [base] defines the 1.00x proportion; [value] is the unrounded current amount. */
data class RatioItem(
    val id: String,
    val base: Double,
    val value: Double = base,
    val step: Double = 0.0,
)

data class RatioSheet(val items: List<RatioItem>, val anchorId: String? = null)

enum class SolveStatus { OK, CLAMPED, BLOCKED_BY_LOCK, INVALID }

data class SolveResult(val sheet: RatioSheet, val status: SolveStatus)

object RatioSolver {
    const val MAX_VALUE = 1_000_000_000.0

    /**
     * No anchor: editing an item scales every item by the same factor.
     * With an anchor: the anchor cannot be edited, and editing another item
     * changes only that item's proportion, leaving the rest where they are.
     */
    fun edit(sheet: RatioSheet, id: String, requested: Double): SolveResult {
        val target = sheet.items.find { it.id == id }
        if (target == null || !requested.isFinite()) return SolveResult(sheet, SolveStatus.INVALID)
        if (id == sheet.anchorId) return SolveResult(sheet, SolveStatus.BLOCKED_BY_LOCK)

        val value = requested.coerceIn(0.0, MAX_VALUE)
        var status = if (value == requested) SolveStatus.OK else SolveStatus.CLAMPED

        val items = if (sheet.anchorId != null) {
            val factor = scaleOf(sheet)
            sheet.items.map {
                if (it.id == id) it.copy(value = value, base = value / factor) else it
            }
        } else if (target.base > 0.0) {
            // Limit the factor so no sibling exceeds MAX_VALUE and ratios survive.
            val largest = sheet.items.maxOf { it.base }
            val wanted = value / target.base
            val factor = wanted.coerceAtMost(MAX_VALUE / largest)
            if (factor < wanted) status = SolveStatus.CLAMPED
            sheet.items.map { it.copy(value = it.base * factor) }
        } else {
            // A zero-base item has no proportion yet, so this edit defines it.
            val factor = scaleOf(sheet).takeIf { it > 0.0 } ?: 1.0
            sheet.items.map {
                if (it.id == id) it.copy(value = value, base = value / factor) else it
            }
        }
        return SolveResult(sheet.copy(items = items), status)
    }

    fun toggleLock(sheet: RatioSheet, id: String): RatioSheet = when {
        sheet.items.none { it.id == id } -> sheet
        sheet.anchorId == id -> sheet.copy(anchorId = null)
        else -> sheet.copy(anchorId = id)
    }

    /** Back to 1.00x and releases the anchor. */
    fun reset(sheet: RatioSheet): RatioSheet =
        RatioSheet(sheet.items.map { it.copy(value = it.base) })

    /** Current multiplier, read from the anchor if there is one. */
    fun scaleOf(sheet: RatioSheet): Double {
        val ref = sheet.items.find { it.id == sheet.anchorId && it.base > 0.0 }
            ?: sheet.items.firstOrNull { it.base > 0.0 }
        val factor = ref?.let { it.value / it.base } ?: 1.0
        return if (factor > 0.0) factor else 1.0
    }

    /** Display rounding only; stored values stay exact so error never accumulates. */
    fun roundToStep(value: Double, step: Double): Double {
        if (step <= 0.0 || !step.isFinite() || !value.isFinite()) return value
        val s = BigDecimal.valueOf(step)
        return BigDecimal.valueOf(value)
            .divide(s, 0, RoundingMode.HALF_UP)
            .multiply(s)
            .toDouble()
    }

    /** Percent change from base, or null when the base is zero. */
    fun deltaPercent(item: RatioItem): Double? =
        if (item.base == 0.0) null else (item.value - item.base) / item.base * 100.0
}
