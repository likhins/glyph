package dev.glyph.domain.ratio

import java.math.BigDecimal

/** Adds [amount] at the current scale, so the new item starts in step with the rest. */
fun RatioSheet.add(id: String, amount: Double): RatioSheet {
    val value = amount.coerceIn(0.0, RatioSolver.MAX_VALUE)
    val base = value / RatioSolver.scaleOf(this)
    return copy(items = items + RatioItem(id, base, value, stepFor(value)))
}

fun RatioSheet.remove(id: String): RatioSheet = RatioSheet(
    items = items.filterNot { it.id == id },
    anchorId = anchorId.takeIf { it != id },
)

/** Matches the typed precision (up to 3 places); small amounts get at least 0.1. */
fun stepFor(amount: Double): Double {
    val places = BigDecimal.valueOf(amount).stripTrailingZeros().scale()
        .coerceIn(if (amount < 10) 1 else 0, 3)
    return BigDecimal.ONE.movePointLeft(places).toDouble()
}
