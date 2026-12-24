package de.jamdevlab.bonanox.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerLogicTest {

    private val min = 60_000L

    @Test
    fun startSetsEndTime() {
        val s = TimerLogic.start(now = 1_000, durationMs = 30 * min)
        assertEquals(1_000 + 30 * min, s.endAt)
        assertEquals(30 * min, s.totalMs)
    }

    @Test(expected = IllegalArgumentException::class)
    fun startRejectsTooShortDuration() {
        TimerLogic.start(now = 0, durationMs = 59_999)
    }

    @Test
    fun remainingAndProgress() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        assertEquals(10 * min, s.remainingMs(0))
        assertEquals(0.5f, s.progress(5 * min), 1e-6f)
        assertEquals(0L, s.remainingMs(20 * min))
        assertEquals(0f, s.progress(20 * min), 1e-6f)
    }

    @Test
    fun adjustExtendsEnd() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        val e = TimerLogic.adjust(s, now = 2 * min, deltaMs = 5 * min) as TimerState.Running
        assertEquals(15 * min, e.endAt)
        assertEquals(0L, e.startedAt)
    }

    @Test
    fun adjustExtendsOverdueTimerFromNow() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        val e = TimerLogic.adjust(s, now = 12 * min, deltaMs = 5 * min) as TimerState.Running
        assertEquals(17 * min, e.endAt)
    }

    @Test
    fun adjustShortens() {
        val s = TimerLogic.start(now = 0, durationMs = 30 * min)
        val e = TimerLogic.adjust(s, now = 5 * min, deltaMs = -10 * min) as TimerState.Running
        assertEquals(20 * min, e.endAt)
    }

    @Test
    fun adjustShortenKeepsOneMinute() {
        val s = TimerLogic.start(now = 0, durationMs = 30 * min)
        val e = TimerLogic.adjust(s, now = 27 * min, deltaMs = -10 * min) as TimerState.Running
        assertEquals(28 * min, e.endAt)
    }

    @Test
    fun adjustShortenNeverLengthens() {
        val s = TimerLogic.start(now = 0, durationMs = 30 * min)
        val now = 30 * min - 20_000 // 20 s left, less than the 1 min floor
        val e = TimerLogic.adjust(s, now = now, deltaMs = -10 * min) as TimerState.Running
        assertEquals(30 * min, e.endAt)
    }

    @Test
    fun adjustIdleOrZeroDoesNothing() {
        assertSame(TimerState.Idle, TimerLogic.adjust(TimerState.Idle, 0, min))
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        assertSame(s, TimerLogic.adjust(s, 0, 0))
    }

    @Test
    fun phases() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        val fade = 60_000L
        assertEquals(Phase.IDLE, TimerLogic.phase(TimerState.Idle, 0, fade))
        assertEquals(Phase.COUNTING, TimerLogic.phase(s, 8 * min, fade))
        assertEquals(Phase.FADING, TimerLogic.phase(s, 9 * min, fade))
        assertEquals(Phase.FADING, TimerLogic.phase(s, 10 * min - 1, fade))
        assertEquals(Phase.DUE, TimerLogic.phase(s, 10 * min, fade))
        assertEquals(Phase.COUNTING, TimerLogic.phase(s, 10 * min - 1, fadeMs = 0))
    }

    @Test
    fun restoreDropsOnlyTimersThatEndedTooLongAgo() {
        val running = TimerState.Running(min, 10 * min)
        assertEquals(running, TimerLogic.restore(min, 10 * min, now = 5 * min, maxLateMs = 2 * min))
        assertEquals(TimerState.Idle, TimerLogic.restore(min, 10 * min, now = 13 * min, maxLateMs = 2 * min))
        assertEquals(running, TimerLogic.restore(min, 10 * min, now = 13 * min, maxLateMs = 60 * min))
        assertEquals(TimerState.Idle, TimerLogic.restore(0, 0, now = 0, maxLateMs = 60 * min))
    }

    @Test
    fun attentiveWindow() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        assertFalse(TimerLogic.isAttentive(s, 7 * min, fadeMs = min, windowMs = 2 * min))
        assertTrue(TimerLogic.isAttentive(s, 8 * min, fadeMs = min, windowMs = 2 * min))
        assertTrue(TimerLogic.isAttentive(s, 9 * min + 30_000, fadeMs = min, windowMs = 2 * min))
        assertFalse(TimerLogic.isAttentive(s, 10 * min, fadeMs = min, windowMs = 2 * min))
        // A long fade widens the window.
        assertTrue(TimerLogic.isAttentive(s, 6 * min, fadeMs = 4 * min, windowMs = 2 * min))
        assertFalse(TimerLogic.isAttentive(TimerState.Idle, 0, min, min))
    }

    @Test
    fun nextWakeAtWalksThroughBoundaries() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        val fade = min
        val window = 2 * min
        assertEquals(8 * min, TimerLogic.nextWakeAt(s, now = 0, fadeMs = fade, windowMs = window))
        assertEquals(9 * min, TimerLogic.nextWakeAt(s, now = 8 * min, fadeMs = fade, windowMs = window))
        assertEquals(10 * min, TimerLogic.nextWakeAt(s, now = 9 * min, fadeMs = fade, windowMs = window))
        assertEquals(10 * min, TimerLogic.nextWakeAt(s, now = 11 * min, fadeMs = fade, windowMs = window))
    }

    @Test
    fun nextWakeAtWithoutFadeOrWindow() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        assertEquals(10 * min, TimerLogic.nextWakeAt(s, now = 0, fadeMs = 0, windowMs = 0))
    }
}
