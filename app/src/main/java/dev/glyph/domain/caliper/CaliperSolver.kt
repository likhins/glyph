package dev.glyph.domain.caliper

import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/** [factor] is how many B units make one A unit. */
enum class UnitPair(val title: String, val unitA: String, val unitB: String, val factor: Double) {
    LENGTH("mm ↔ in", "mm", "in", 1.0 / 25.4),
    MASS("g ↔ oz", "g", "oz", 1.0 / 28.349523125),
    CUSTOM("Custom", "A", "B", 1.0),
}

object CaliperSolver {
    /** Smallest 1, 2 or 5 × 10ⁿ that is at least [minimum]. */
    fun niceStep(minimum: Double): Double {
        val power = 10.0.pow(floor(log10(minimum)))
        return listOf(1.0, 2.0, 5.0, 10.0).first { it * power >= minimum * 0.999 } * power
    }
}
