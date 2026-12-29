package dev.glyph.domain.ratio

import dev.glyph.domain.ratio.RatioSolver.deltaPercent
import dev.glyph.domain.ratio.RatioSolver.edit
import dev.glyph.domain.ratio.RatioSolver.roundToStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RatioSolverTest {
    private val sheet = RatioSheet(listOf(RatioItem("flour", 500.0), RatioItem("water", 350.0)))

    private fun RatioSheet.values() = items.map { it.value }

    private fun check(expected: List<Double>, actual: RatioSheet) =
        expected.zip(actual.values()).forEach { (e, a) -> assertEquals(e, a, 1e-9) }

    @Test fun editScalesAll() = check(listOf(1000.0, 700.0), edit(sheet, "water", 700.0).sheet)

    @Test fun anchorCannotBeEdited() {
        val result = edit(RatioSolver.toggleLock(sheet, "flour"), "flour", 900.0)
        assertEquals(SolveStatus.BLOCKED_BY_LOCK, result.status)
        check(listOf(500.0, 350.0), result.sheet)
    }

    @Test fun lockedEditRebasesOnlyThatItem() {
        val doubled = edit(sheet, "flour", 1000.0).sheet
        val result = edit(RatioSolver.toggleLock(doubled, "flour"), "water", 800.0).sheet
        check(listOf(1000.0, 800.0), result)
        assertEquals(400.0, result.items[1].base, 1e-9)
        check(listOf(500.0, 400.0), RatioSolver.reset(result))
        assertNull(RatioSolver.reset(result).anchorId)
    }

    @Test fun recoversFromZero() {
        val zero = edit(sheet, "flour", 0.0).sheet
        check(listOf(500.0, 350.0), edit(zero, "flour", 500.0).sheet)
    }

    @Test fun clampsAndRejects() {
        assertEquals(SolveStatus.CLAMPED, edit(sheet, "water", -1.0).status)
        val huge = edit(sheet, "water", RatioSolver.MAX_VALUE)
        assertEquals(SolveStatus.CLAMPED, huge.status)
        assertEquals(RatioSolver.MAX_VALUE, huge.sheet.items[0].value, 1e-3)
        assertEquals(SolveStatus.INVALID, edit(sheet, "water", Double.NaN).status)
        assertEquals(SolveStatus.INVALID, edit(sheet, "salt", 1.0).status)
    }

    @Test fun rounding() {
        assertEquals(0.3, roundToStep(0.1 + 0.2, 0.1), 0.0)
        assertEquals(13.0, roundToStep(12.5, 1.0), 0.0)
        assertEquals(12.34, roundToStep(12.34, 0.0), 0.0)
    }

    @Test fun delta() {
        assertEquals(50.0, deltaPercent(RatioItem("a", 10.0, 15.0))!!, 1e-9)
        assertNull(deltaPercent(RatioItem("a", 0.0, 5.0)))
    }
}
