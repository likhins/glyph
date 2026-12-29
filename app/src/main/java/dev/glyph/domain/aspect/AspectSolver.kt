package dev.glyph.domain.aspect

import kotlin.math.max
import kotlin.math.min

data class Dimensions(val width: Double, val height: Double)

data class SimpleRatio(val width: Int, val height: Int)

object AspectSolver {
    private const val MM_PER_INCH = 25.4

    fun simplify(width: Int, height: Int): SimpleRatio? {
        if (width <= 0 || height <= 0) return null
        val divisor = gcd(width, height)
        return SimpleRatio(width / divisor, height / divisor)
    }

    fun heightFor(width: Double, ratio: SimpleRatio): Double? =
        if (valid(width) && valid(ratio)) width * ratio.height / ratio.width else null

    fun widthFor(height: Double, ratio: SimpleRatio): Double? =
        if (valid(height) && valid(ratio)) height * ratio.width / ratio.height else null

    /** Largest size with the source's shape that sits inside [bounds]. */
    fun fit(source: Dimensions, bounds: Dimensions): Dimensions? =
        scaled(source, bounds) { x, y -> min(x, y) }

    /** Smallest size with the source's shape that covers [bounds]. */
    fun fill(source: Dimensions, bounds: Dimensions): Dimensions? =
        scaled(source, bounds) { x, y -> max(x, y) }

    fun pixelsToInches(pixels: Double, ppi: Double): Double? =
        if (valid(pixels) && valid(ppi)) pixels / ppi else null

    fun pixelsToMm(pixels: Double, ppi: Double): Double? =
        pixelsToInches(pixels, ppi)?.times(MM_PER_INCH)

    fun inchesToPixels(inches: Double, ppi: Double): Double? =
        if (valid(inches) && valid(ppi)) inches * ppi else null

    fun mmToPixels(mm: Double, ppi: Double): Double? =
        inchesToPixels(mm / MM_PER_INCH, ppi)

    private inline fun scaled(
        source: Dimensions,
        bounds: Dimensions,
        pick: (Double, Double) -> Double,
    ): Dimensions? {
        if (!valid(source.width) || !valid(source.height)) return null
        if (!valid(bounds.width) || !valid(bounds.height)) return null
        val k = pick(bounds.width / source.width, bounds.height / source.height)
        return Dimensions(source.width * k, source.height * k)
    }

    private fun valid(x: Double) = x.isFinite() && x > 0.0

    private fun valid(r: SimpleRatio) = r.width > 0 && r.height > 0

    private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
}
