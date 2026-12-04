package de.jamdevlab.bonanox.core

import org.junit.Assert.assertEquals
import org.junit.Test

class DialMathTest {

    @Test
    fun angleOf() {
        assertEquals(0f, DialMath.angleOf(0f, -10f), 1e-3f)   // 12 o'clock
        assertEquals(90f, DialMath.angleOf(10f, 0f), 1e-3f)   // 3 o'clock
        assertEquals(180f, DialMath.angleOf(0f, 10f), 1e-3f)  // 6 o'clock
        assertEquals(270f, DialMath.angleOf(-10f, 0f), 1e-3f) // 9 o'clock
    }

    @Test
    fun wrapDeltaAcrossTwelve() {
        assertEquals(20f, DialMath.wrapDelta(350f, 10f), 1e-3f)
        assertEquals(-20f, DialMath.wrapDelta(10f, 350f), 1e-3f)
        assertEquals(30f, DialMath.wrapDelta(60f, 90f), 1e-3f)
    }

    @Test
    fun multipleTurnsAccumulate() {
        var m = 30f
        // Two full clockwise turns in 30° steps.
        repeat(24) { m = DialMath.applyDelta(m, 30f) }
        assertEquals(150f, m, 1e-3f)
    }

    @Test
    fun clampedAtBounds() {
        assertEquals(1f, DialMath.applyDelta(5f, -360f), 1e-3f)
        assertEquals(DialMath.MAX_MINUTES.toFloat(), DialMath.applyDelta(DialMath.MAX_MINUTES - 1f, 360f), 1e-3f)
    }

    @Test
    fun laps() {
        assertEquals(0 to 45, DialMath.laps(45))
        assertEquals(0 to 60, DialMath.laps(60))
        assertEquals(1 to 25, DialMath.laps(85))
        assertEquals(1 to 60, DialMath.laps(120))
        assertEquals(0 to 0, DialMath.laps(0))
    }
}
