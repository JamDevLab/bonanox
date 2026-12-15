package de.jamdevlab.bonanox.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class TimeCalcTest {

    private val berlin = ZoneId.of("Europe/Berlin")
    private val min = 60_000L

    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int, s: Int = 0): Long =
        LocalDateTime.of(y, mo, d, h, mi, s).atZone(berlin).toInstant().toEpochMilli()

    @Test
    fun laterToday() {
        val now = at(2026, 6, 1, 22, 0)
        assertEquals(90 * min, TimeCalc.millisUntil(now, LocalTime.of(23, 30), berlin))
    }

    @Test
    fun acrossMidnight() {
        val now = at(2026, 6, 1, 23, 0)
        assertEquals(90 * min, TimeCalc.millisUntil(now, LocalTime.of(0, 30), berlin))
    }

    @Test
    fun alreadyPassedMeansTomorrow() {
        val now = at(2026, 6, 1, 23, 45)
        assertEquals(24 * 60 * min - 15 * min, TimeCalc.millisUntil(now, LocalTime.of(23, 30), berlin))
    }

    @Test
    fun sameMinuteMeansTomorrow() {
        val now = at(2026, 6, 1, 23, 30, 20)
        val expected = 24 * 60 * min - 20_000
        assertEquals(expected, TimeCalc.millisUntil(now, LocalTime.of(23, 30), berlin))
    }

    @Test
    fun dstSpringForwardNight() {
        // 2026-03-29 02:00 -> 03:00 in Berlin: the night is one hour shorter.
        val now = at(2026, 3, 28, 23, 0)
        assertEquals(7 * 60 * min, TimeCalc.millisUntil(now, LocalTime.of(7, 0), berlin))
    }

    @Test
    fun formatRemaining() {
        assertEquals("0:00", TimeCalc.formatRemaining(0))
        assertEquals("0:01", TimeCalc.formatRemaining(1))
        assertEquals("0:59", TimeCalc.formatRemaining(59_000))
        assertEquals("45:00", TimeCalc.formatRemaining(45 * min))
        assertEquals("1:05:03", TimeCalc.formatRemaining(3_903_000))
        assertEquals("0:00", TimeCalc.formatRemaining(-5))
    }

    @Test
    fun minutesLeft() {
        assertEquals(0, TimeCalc.minutesLeft(0))
        assertEquals(1, TimeCalc.minutesLeft(1))
        assertEquals(1, TimeCalc.minutesLeft(min))
        assertEquals(2, TimeCalc.minutesLeft(min + 1))
        assertEquals(0, TimeCalc.minutesLeft(-5))
    }

    @Test
    fun msToNextMinute() {
        assertEquals(1L, TimeCalc.msToNextMinute(min + 1))
        assertEquals(min, TimeCalc.msToNextMinute(2 * min))
        assertEquals(30_000L, TimeCalc.msToNextMinute(90_000))
    }

    @Test
    fun formatHoursMinutes() {
        assertEquals("1:25", TimeCalc.formatHoursMinutes(85))
        assertEquals("2:00", TimeCalc.formatHoursMinutes(120))
        assertEquals("0:45", TimeCalc.formatHoursMinutes(45))
    }

    @Test
    fun formatClock() {
        assertEquals("07:05", TimeCalc.formatClock(at(2026, 6, 1, 7, 5), berlin))
    }
}
