package de.jamdevlab.bonanox.core

import kotlin.math.roundToInt

/**
 * Geometry for the clock-time dial: a 12-hour clock face. The knob always means the *next*
 * occurrence of that time, so the dial covers "now" up to 12 hours ahead. Times are minutes of the
 * day (0..1439).
 */
object ClockMath {
    const val MINUTES_PER_DAY = 24 * 60
    const val MINUTES_ON_FACE = 12 * 60
    const val STEP = 5

    /** Position on the 12-hour face in minutes (0 = 12 o'clock). */
    fun facePosition(minuteOfDay: Int): Int = floorMod(minuteOfDay, MINUTES_ON_FACE)

    /** Angle of a time on the face, 0° at 12 o'clock, clockwise. */
    fun angleOf(minuteOfDay: Int): Float = facePosition(minuteOfDay) * 360f / MINUTES_ON_FACE

    /** Clockwise distance on the face from [fromMinuteOfDay] to [toMinuteOfDay], in 0..719 minutes. */
    fun faceDistance(fromMinuteOfDay: Int, toMinuteOfDay: Int): Int =
        floorMod(facePosition(toMinuteOfDay) - facePosition(fromMinuteOfDay), MINUTES_ON_FACE)

    /**
     * Time picked by pointing at [angleDeg]: snapped to [STEP] minutes and taken as the next occurrence
     * after [nowMinuteOfDay] (1 minute to 12 hours ahead).
     */
    fun timeAt(angleDeg: Float, nowMinuteOfDay: Int): Int {
        val pos = floorMod((angleDeg / 360f * MINUTES_ON_FACE / STEP).roundToInt() * STEP, MINUTES_ON_FACE)
        var ahead = floorMod(pos - facePosition(nowMinuteOfDay), MINUTES_ON_FACE)
        if (ahead == 0) ahead = MINUTES_ON_FACE
        return floorMod(nowMinuteOfDay + ahead, MINUTES_PER_DAY)
    }

    /** One [STEP] later or earlier, snapped to the grid (23:57 -> 0:00 / 23:55), wrapping around midnight. */
    fun step(minuteOfDay: Int, up: Boolean): Int {
        val next = if (up) (minuteOfDay / STEP + 1) * STEP else ((minuteOfDay + STEP - 1) / STEP - 1) * STEP
        return floorMod(next, MINUTES_PER_DAY)
    }

    private fun floorMod(a: Int, b: Int) = Math.floorMod(a, b)
}

/**
 * Clock-time quick picks (minutes of the day). Sorted from noon onwards, so an evening like
 * 22:00, 23:30, 0:00 keeps its natural order across midnight.
 */
object ClockPresets {
    const val MAX_COUNT = 6
    private const val NOON = 12 * 60
    val DEFAULT = listOf(22 * 60, 22 * 60 + 30, 23 * 60, 23 * 60 + 30)

    fun normalize(values: List<Int>): List<Int> =
        values.filter { it in 0 until ClockMath.MINUTES_PER_DAY }.distinct()
            .sortedBy { Math.floorMod(it - NOON, ClockMath.MINUTES_PER_DAY) }
            .take(MAX_COUNT).ifEmpty { DEFAULT }

    fun parse(raw: String?): List<Int> =
        if (raw.isNullOrBlank()) DEFAULT else normalize(raw.split(',').mapNotNull { it.trim().toIntOrNull() })

    fun format(values: List<Int>): String = normalize(values).joinToString(",")
}
