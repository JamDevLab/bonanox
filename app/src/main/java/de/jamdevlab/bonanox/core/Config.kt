package de.jamdevlab.bonanox.core

/**
 * Parsing and validation of user-configurable lists, stored as simple comma-separated strings.
 */
object Presets {
    const val MAX_COUNT = 6
    const val MAX_MINUTES = 24 * 60
    val DEFAULT = listOf(15, 30, 45, 60, 90)

    /** Sorted, unique, within 1..[MAX_MINUTES], at most [MAX_COUNT] entries. Falls back to [DEFAULT]. */
    fun normalize(values: List<Int>): List<Int> =
        values.filter { it in 1..MAX_MINUTES }.distinct().sorted().take(MAX_COUNT).ifEmpty { DEFAULT }

    fun parse(raw: String?): List<Int> =
        if (raw.isNullOrBlank()) DEFAULT else normalize(raw.split(',').mapNotNull { it.trim().toIntOrNull() })

    fun format(values: List<Int>): String = normalize(values).joinToString(",")
}

/**
 * Buttons in the notification, widget and running screen. Each value is a time change in minutes
 * (negative = shorter); [STOP] (0) means the stop button.
 */
object TimerButtons {
    const val STOP = 0
    const val MAX_COUNT = 3
    const val LIMIT_MINUTES = 120
    val DEFAULT = listOf(10, -10, STOP)

    fun normalize(values: List<Int>): List<Int> =
        values.filter { it in -LIMIT_MINUTES..LIMIT_MINUTES }.take(MAX_COUNT).ifEmpty { DEFAULT }

    fun parse(raw: String?): List<Int> =
        if (raw.isNullOrBlank()) DEFAULT else normalize(raw.split(',').mapNotNull { it.trim().toIntOrNull() })

    fun format(values: List<Int>): String = normalize(values).joinToString(",")

    /** Step through the values a button can take in settings: ..., -10, -5, Stop, +5, +10, ... */
    fun step(value: Int, up: Boolean): Int {
        val next = value + if (up) 5 else -5
        return next.coerceIn(-LIMIT_MINUTES, LIMIT_MINUTES)
    }
}
