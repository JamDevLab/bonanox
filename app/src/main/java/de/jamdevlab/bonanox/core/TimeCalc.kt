package de.jamdevlab.bonanox.core

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.ceil

object TimeCalc {

    /**
     * Milliseconds from [nowMillis] until the next occurrence of [target] in [zone].
     * If the time has already passed today (or is right now), the next day is used,
     * so "23:30" entered at 23:45 means tomorrow 23:30 and "00:30" at 23:00 works across midnight.
     * Uses ZonedDateTime so DST changes are handled correctly.
     */
    fun millisUntil(nowMillis: Long, target: LocalTime, zone: ZoneId): Long {
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zone)
        var candidate = now.with(target).withSecond(0).withNano(0)
        if (!candidate.isAfter(now)) candidate = now.toLocalDate().plusDays(1).atTime(target).atZone(zone)
        return candidate.toInstant().toEpochMilli() - nowMillis
    }

    /** Formats a remaining time as "m:ss" or "h:mm:ss". Seconds are rounded up, so "0:00" only shows at the very end. */
    fun formatRemaining(ms: Long): String {
        val totalSeconds = ceil(ms.coerceAtLeast(0) / 1000.0).toLong()
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    /** Whole minutes left, rounded up, so "1" shows until the very end. */
    fun minutesLeft(ms: Long): Int = ceil(ms.coerceAtLeast(0) / 60_000.0).toInt()

    /** Milliseconds until [minutesLeft] next changes. */
    fun msToNextMinute(ms: Long): Long = (ms % 60_000).let { if (it <= 0) 60_000 else it }

    /** Formats a duration in whole minutes as "h:mm", e.g. 85 -> "1:25". */
    fun formatHoursMinutes(minutes: Int): String = "%d:%02d".format(minutes / 60, minutes % 60)

    /** Formats an epoch time as "HH:mm" in [zone]. */
    fun formatClock(epochMillis: Long, zone: ZoneId): String {
        val t = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalTime()
        return "%02d:%02d".format(t.hour, t.minute)
    }
}
