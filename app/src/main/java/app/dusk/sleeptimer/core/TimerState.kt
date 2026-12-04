package app.dusk.sleeptimer.core

/**
 * State of the sleep timer. Pure Kotlin (no Android types) so it can be unit tested on the JVM.
 * All timestamps are wall-clock epoch milliseconds.
 */
sealed interface TimerState {

    data object Idle : TimerState

    data class Running(val startedAt: Long, val endAt: Long) : TimerState {
        init {
            require(endAt > startedAt) { "endAt must be after startedAt" }
        }

        val totalMs: Long get() = endAt - startedAt

        fun remainingMs(now: Long): Long = (endAt - now).coerceAtLeast(0)

        /** 1.0 right after start, 0.0 when the timer is due. */
        fun progress(now: Long): Float = remainingMs(now).toFloat() / totalMs.toFloat()
    }
}

/** What the timer should be doing right now. */
enum class Phase { IDLE, COUNTING, FADING, DUE }

object TimerLogic {

    const val MIN_DURATION_MS = 60_000L

    fun start(now: Long, durationMs: Long): TimerState.Running {
        require(durationMs >= MIN_DURATION_MS) { "duration must be at least one minute" }
        return TimerState.Running(startedAt = now, endAt = now + durationMs)
    }

    /**
     * Adds [extraMs] to a running timer. If the timer is already overdue, the extension
     * counts from [now] so the user always gets the full extra time.
     */
    fun extend(state: TimerState, now: Long, extraMs: Long): TimerState {
        require(extraMs > 0) { "extension must be positive" }
        return when (state) {
            TimerState.Idle -> state
            is TimerState.Running -> state.copy(endAt = maxOf(state.endAt, now) + extraMs)
        }
    }

    fun phase(state: TimerState, now: Long, fadeMs: Long): Phase = when (state) {
        TimerState.Idle -> Phase.IDLE
        is TimerState.Running -> {
            val remaining = state.remainingMs(now)
            when {
                remaining <= 0 -> Phase.DUE
                fadeMs > 0 && remaining <= fadeMs -> Phase.FADING
                else -> Phase.COUNTING
            }
        }
    }

    /** When the service needs to wake up next: at fade start, or at the end if no fade. */
    fun nextWakeAt(state: TimerState.Running, fadeMs: Long): Long =
        if (fadeMs > 0) maxOf(state.startedAt, state.endAt - fadeMs) else state.endAt
}
