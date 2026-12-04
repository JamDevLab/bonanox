package de.jamdevlab.bonanox.core

import kotlin.math.atan2

/**
 * Geometry for the duration dial: one full turn = [MINUTES_PER_TURN] minutes, and the dial can be
 * turned several times. Instead of mapping the absolute angle to minutes (which would only allow one
 * turn), every drag step adds the angle *difference* since the last step.
 */
object DialMath {
    const val MINUTES_PER_TURN = 60
    const val MIN_MINUTES = 1
    const val MAX_MINUTES = 12 * 60

    /** Angle of a point relative to the center, 0° at 12 o'clock, growing clockwise, in [0, 360). */
    fun angleOf(dx: Float, dy: Float): Float {
        val deg = Math.toDegrees(atan2(dx.toDouble(), -dy.toDouble())).toFloat()
        return (deg + 360f) % 360f
    }

    /** Shortest signed rotation from [from] to [to], in (-180, 180]. Crossing 12 o'clock works naturally. */
    fun wrapDelta(from: Float, to: Float): Float {
        var d = to - from
        while (d > 180f) d -= 360f
        while (d <= -180f) d += 360f
        return d
    }

    /** New (unrounded) minute value after rotating by [deltaDeg]. */
    fun applyDelta(minutes: Float, deltaDeg: Float): Float =
        (minutes + deltaDeg / 360f * MINUTES_PER_TURN).coerceIn(MIN_MINUTES.toFloat(), MAX_MINUTES.toFloat())

    /** Completed full turns, and minutes within the current turn (60 instead of 0 for whole hours). */
    fun laps(minutes: Int): Pair<Int, Int> {
        if (minutes <= 0) return 0 to 0
        val part = minutes % MINUTES_PER_TURN
        return if (part == 0) (minutes / MINUTES_PER_TURN - 1) to MINUTES_PER_TURN
        else (minutes / MINUTES_PER_TURN) to part
    }

    /** Step used by screen readers (TalkBack swipe up/down or volume keys). */
    const val A11Y_STEP = 5

    /**
     * Screen readers ask for a new value; we only take its direction and move one 5-minute step,
     * snapping to the 5-minute grid (47 -> 50 up, 47 -> 45 down).
     */
    fun accessibilityStep(current: Int, requested: Float): Int {
        val next = when {
            requested > current -> (current / A11Y_STEP + 1) * A11Y_STEP
            requested < current -> ((current - 1) / A11Y_STEP) * A11Y_STEP
            else -> current
        }
        return next.coerceIn(MIN_MINUTES, MAX_MINUTES)
    }
}
