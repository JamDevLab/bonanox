package de.jamdevlab.bonanox

import android.content.Context
import android.text.format.DateFormat
import java.util.Date
import java.util.TimeZone

/** "23:05" or "11:05 PM", as set in the system's date and time settings. */
fun Context.formatClock(epochMillis: Long): String = DateFormat.getTimeFormat(this).format(Date(epochMillis))

/** Like [formatClock] for a minute of the day. UTC has no daylight saving gap, so every minute exists. */
fun Context.formatMinuteOfDay(minuteOfDay: Int): String =
    DateFormat.getTimeFormat(this).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(minuteOfDay * 60_000L))
