package de.jamdevlab.bonanox.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FadeTest {

    @Test
    fun factorBoundaries() {
        assertEquals(1f, Fade.factor(remainingMs = 60_000, fadeMs = 30_000), 0f)
        assertEquals(1f, Fade.factor(remainingMs = 30_000, fadeMs = 30_000), 0f)
        assertEquals(0f, Fade.factor(remainingMs = 0, fadeMs = 30_000), 0f)
        assertEquals(0.25f, Fade.factor(remainingMs = 15_000, fadeMs = 30_000), 1e-6f)
    }

    @Test
    fun factorWithoutFade() {
        assertEquals(1f, Fade.factor(remainingMs = 1, fadeMs = 0), 0f)
        assertEquals(0f, Fade.factor(remainingMs = 0, fadeMs = 0), 0f)
    }

    @Test
    fun factorIsMonotonic() {
        var last = 0f
        for (r in 0..30_000 step 500) {
            val f = Fade.factor(r.toLong(), 30_000)
            assertTrue("factor must not decrease as remaining grows", f >= last)
            last = f
        }
    }

    @Test
    fun dimAlpha() {
        assertEquals(0f, Fade.dimAlpha(1f), 0f)
        assertEquals(Fade.MAX_DIM, Fade.dimAlpha(0f), 0f)
        assertEquals(Fade.MAX_DIM / 2, Fade.dimAlpha(0.5f), 1e-6f)
        // Never above the limit, so touches still pass through on Android 12+.
        assertTrue(Fade.dimAlpha(-1f) <= 0.8f)
    }

    @Test
    fun volumeIndex() {
        assertEquals(10, Fade.volumeIndex(original = 10, factor = 1f))
        assertEquals(5, Fade.volumeIndex(original = 10, factor = 0.5f))
        assertEquals(0, Fade.volumeIndex(original = 10, factor = 0f))
        // Stays audible until the very end.
        assertEquals(1, Fade.volumeIndex(original = 10, factor = 0.01f))
        assertEquals(0, Fade.volumeIndex(original = 0, factor = 1f))
        assertEquals(10, Fade.volumeIndex(original = 10, factor = 3f))
    }
}
