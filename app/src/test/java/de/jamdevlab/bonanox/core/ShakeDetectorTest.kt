package de.jamdevlab.bonanox.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakeDetectorTest {

    private val strong = 30f // ~3 g
    private val rest = 9.81f // 1 g, phone lying still

    @Test
    fun threeStrongPeaksAreAShake() {
        val d = ShakeDetector()
        assertFalse(d.onSample(0, strong, 0f, 0f))
        assertFalse(d.onSample(200, 0f, strong, 0f))
        assertTrue(d.onSample(400, strong, 0f, 0f))
    }

    @Test
    fun restingPhoneIsNoShake() {
        val d = ShakeDetector()
        for (t in 0L..5_000L step 20) assertFalse(d.onSample(t, 0f, 0f, rest))
    }

    @Test
    fun singleBumpIsNoShake() {
        val d = ShakeDetector()
        assertFalse(d.onSample(0, strong, 0f, 0f))
        assertFalse(d.onSample(2_000, strong, 0f, 0f))
        assertFalse(d.onSample(4_000, strong, 0f, 0f))
    }

    @Test
    fun peaksTooCloseCountOnce() {
        val d = ShakeDetector()
        assertFalse(d.onSample(0, strong, 0f, 0f))
        assertFalse(d.onSample(50, strong, 0f, 0f))
        assertFalse(d.onSample(100, strong, 0f, 0f))
        // Only the peak at 0 counted so far; two more distinct peaks are needed.
        assertFalse(d.onSample(300, strong, 0f, 0f))
        assertTrue(d.onSample(500, strong, 0f, 0f))
    }

    @Test
    fun cooldownPreventsDoubleTrigger() {
        val d = ShakeDetector()
        var shakes = 0
        for (t in 0L..1_800L step 200) if (d.onSample(t, strong, 0f, 0f)) shakes++
        assertEquals(1, shakes)
        // After the cooldown a new shake is detected again.
        var later = 0
        for (t in 3_000L..3_400L step 200) if (d.onSample(t, strong, 0f, 0f)) later++
        assertEquals(1, later)
    }
}
