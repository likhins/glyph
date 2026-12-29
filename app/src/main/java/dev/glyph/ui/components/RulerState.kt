package dev.glyph.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.setValue
import dev.glyph.domain.ratio.RatioSolver
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToLong

/** Scrub position in tick units: unsnapped while moving, emitted snapped to [step]. */
internal class RulerState(value: Double, val step: Double, private val majorEvery: Int) {
    var position by mutableDoubleStateOf(value / step)
        private set
    var lastEmitted = value
        private set

    fun sync(value: Double) {
        lastEmitted = value
        position = value / step
    }

    /** Returns true if a major tick was reached. */
    fun move(ticks: Double, min: Double, max: Double, emit: (Double) -> Unit): Boolean {
        val old = position
        val new = (old + ticks).coerceIn(min / step, max / step)
        position = new
        publish(new.roundToLong() * step, min, max, emit)
        val o = old / majorEvery
        val n = new / majorEvery
        return if (new > old) floor(n) > floor(o) else ceil(n) < ceil(o)
    }

    fun snap(min: Double, max: Double, emit: (Double) -> Unit) {
        position = position.roundToLong().toDouble().coerceIn(min / step, max / step)
        publish(position * step, min, max, emit)
    }

    private fun publish(raw: Double, min: Double, max: Double, emit: (Double) -> Unit) {
        val next = RatioSolver.roundToStep(raw, step).coerceIn(min, max)
        if (next != lastEmitted) {
            lastEmitted = next
            emit(next)
        }
    }
}
