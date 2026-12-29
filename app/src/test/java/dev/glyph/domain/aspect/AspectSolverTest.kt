package dev.glyph.domain.aspect

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AspectSolverTest {
    private val wide = Dimensions(1920.0, 1080.0)
    private val square = Dimensions(1000.0, 1000.0)

    @Test fun simplifies() {
        assertEquals(SimpleRatio(16, 9), AspectSolver.simplify(1920, 1080))
        assertNull(AspectSolver.simplify(0, 1080))
    }

    @Test fun solvesMissingSide() {
        val r = SimpleRatio(4, 5)
        assertEquals(1350.0, AspectSolver.heightFor(1080.0, r)!!, 1e-9)
        assertEquals(1080.0, AspectSolver.widthFor(1350.0, r)!!, 1e-9)
    }

    @Test fun fitAndFill() {
        val fit = AspectSolver.fit(wide, square)!!
        assertEquals(1000.0, fit.width, 1e-9)
        assertEquals(562.5, fit.height, 1e-9)
        val fill = AspectSolver.fill(wide, square)!!
        assertEquals(1000.0, fill.height, 1e-9)
        assertEquals(1777.7778, fill.width, 1e-3)
    }

    @Test fun printConversion() {
        assertEquals(25.4, AspectSolver.pixelsToMm(300.0, 300.0)!!, 1e-9)
        assertEquals(300.0, AspectSolver.mmToPixels(25.4, 300.0)!!, 1e-9)
        assertNull(AspectSolver.pixelsToInches(300.0, 0.0))
    }
}
