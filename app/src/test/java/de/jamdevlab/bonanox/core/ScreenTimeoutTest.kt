package de.jamdevlab.bonanox.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenTimeoutTest {

    @Test
    fun keepsRealTimeouts() {
        assertEquals(15_000, ScreenTimeout.originalToSave(15_000))
        assertEquals(600_000, ScreenTimeout.originalToSave(600_000))
    }

    @Test
    fun replacesLeftoverShortTimeout() {
        assertEquals(ScreenTimeout.DEFAULT_MS, ScreenTimeout.originalToSave(ScreenTimeout.SHORT_MS))
        assertEquals(ScreenTimeout.DEFAULT_MS, ScreenTimeout.originalToSave(0))
    }
}
