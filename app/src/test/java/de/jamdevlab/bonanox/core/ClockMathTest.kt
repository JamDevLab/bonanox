package de.jamdevlab.bonanox.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ClockMathTest {

    private fun t(h: Int, m: Int) = h * 60 + m

    @Test
    fun angleUsesTwelveHourFace() {
        assertEquals(0f, ClockMath.angleOf(t(0, 0)), 0.01f)
        assertEquals(0f, ClockMath.angleOf(t(12, 0)), 0.01f)
        assertEquals(90f, ClockMath.angleOf(t(15, 0)), 0.01f)
        assertEquals(345f, ClockMath.angleOf(t(23, 30)), 0.01f)
    }

    @Test
    fun pointingPicksNextOccurrenceWithinTwelveHours() {
        // 21:10, pointing at 11 o'clock -> 23:00 today
        assertEquals(t(23, 0), ClockMath.timeAt(330f, t(21, 10)))
        // 21:10, pointing at 1 o'clock -> 1:00 after midnight
        assertEquals(t(1, 0), ClockMath.timeAt(30f, t(21, 10)))
        // 9:00, pointing at 11:30 -> 11:30 the same morning
        assertEquals(t(11, 30), ClockMath.timeAt(345f, t(9, 0)))
        // pointing just behind "now" means almost 12 hours ahead
        assertEquals(t(8, 55), ClockMath.timeAt(267.5f, t(21, 0)))
    }

    @Test
    fun pointingSnapsToFiveMinutes() {
        // 2.4° = 4.8 minutes -> 5
        assertEquals(t(0, 5), ClockMath.timeAt(2.4f, t(23, 0)))
    }

    @Test
    fun pointingAtNowMeansTwelveHoursAhead() {
        assertEquals(t(10, 0), ClockMath.timeAt(300f, t(22, 0)))
    }

    @Test
    fun faceDistanceIsClockwise() {
        assertEquals(150, ClockMath.faceDistance(t(21, 0), t(23, 30)))
        assertEquals(240, ClockMath.faceDistance(t(22, 0), t(2, 0)))
        assertEquals(0, ClockMath.faceDistance(t(22, 0), t(22, 0)))
    }

    @Test
    fun stepSnapsAndWrapsAroundMidnight() {
        assertEquals(t(0, 0), ClockMath.step(t(23, 57), up = true))
        assertEquals(t(23, 55), ClockMath.step(t(23, 57), up = false))
        assertEquals(t(23, 55), ClockMath.step(t(0, 0), up = false))
        assertEquals(t(22, 5), ClockMath.step(t(22, 0), up = true))
    }

    @Test
    fun clockPresetsSortFromNoonAcrossMidnight() {
        assertEquals(
            listOf(t(22, 0), t(23, 30), t(0, 0), t(1, 0)),
            ClockPresets.normalize(listOf(t(1, 0), t(0, 0), t(23, 30), t(22, 0), t(22, 0))),
        )
        assertEquals(ClockPresets.DEFAULT, ClockPresets.parse(null))
        assertEquals(ClockPresets.DEFAULT, ClockPresets.parse("abc,9999"))
        assertEquals("1320,0", ClockPresets.format(listOf(0, 1320)))
    }
}
