package app.dusk.sleeptimer.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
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
    fun extendAddsToEnd() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        val e = TimerLogic.extend(s, now = 2 * min, extraMs = 5 * min) as TimerState.Running
        assertEquals(15 * min, e.endAt)
        assertEquals(0L, e.startedAt)
    }

    @Test
    fun extendOverdueTimerCountsFromNow() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        val e = TimerLogic.extend(s, now = 12 * min, extraMs = 5 * min) as TimerState.Running
        assertEquals(17 * min, e.endAt)
    }

    @Test
    fun extendIdleDoesNothing() {
        assertSame(TimerState.Idle, TimerLogic.extend(TimerState.Idle, 0, min))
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
    fun nextWakeAt() {
        val s = TimerLogic.start(now = 0, durationMs = 10 * min)
        assertEquals(9 * min, TimerLogic.nextWakeAt(s, fadeMs = min))
        assertEquals(10 * min, TimerLogic.nextWakeAt(s, fadeMs = 0))
        // Fade longer than the whole timer starts fading immediately.
        assertEquals(0L, TimerLogic.nextWakeAt(s, fadeMs = 20 * min))
    }
}
