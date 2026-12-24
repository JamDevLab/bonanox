package de.jamdevlab.bonanox.core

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
     * Moves the end of a running timer by [deltaMs] (positive = longer, negative = shorter).
     *
     * - Extending an overdue timer counts from [now], so the user always gets the full extra time.
     * - Shortening never leaves less than [minRemainingMs], so "-10 min" with 3 minutes left
     *   ends the timer gently instead of instantly.
     */
    fun adjust(state: TimerState, now: Long, deltaMs: Long, minRemainingMs: Long = MIN_DURATION_MS): TimerState {
        if (state !is TimerState.Running || deltaMs == 0L) return state
        val newEnd = if (deltaMs > 0) {
            maxOf(state.endAt, now) + deltaMs
        } else {
            val floor = now + minRemainingMs
            // If the timer is already below the floor, shortening must not lengthen it.
            maxOf(state.endAt + deltaMs, minOf(floor, state.endAt))
        }
        return if (newEnd > state.startedAt) state.copy(endAt = newEnd) else state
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

    /** The stored timer, or idle if there is none or it ended more than [maxLateMs] ago. */
    fun restore(startedAt: Long, endAt: Long, now: Long, maxLateMs: Long): TimerState =
        if (startedAt > 0 && endAt > startedAt && endAt >= now - maxLateMs) TimerState.Running(startedAt, endAt)
        else TimerState.Idle

    /**
     * True in the last [windowMs] before the end (and during the fade): the "is the user still awake?"
     * window in which shaking or turning on the screen extends the timer.
     */
    fun isAttentive(state: TimerState, now: Long, fadeMs: Long, windowMs: Long): Boolean {
        if (state !is TimerState.Running) return false
        val remaining = state.remainingMs(now)
        return remaining > 0 && remaining <= maxOf(fadeMs, windowMs)
    }

    /**
     * The next moment the service has to act: start of the attentive window, start of the fade,
     * or the end. Returns the first of those that lies after [now].
     */
    fun nextWakeAt(state: TimerState.Running, now: Long, fadeMs: Long, windowMs: Long): Long =
        listOf(state.endAt - maxOf(fadeMs, windowMs), state.endAt - fadeMs, state.endAt)
            .filter { it > now }
            .minOrNull() ?: state.endAt
}
