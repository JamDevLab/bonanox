package de.jamdevlab.bonanox

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import de.jamdevlab.bonanox.core.ClockPresets
import de.jamdevlab.bonanox.core.Presets
import de.jamdevlab.bonanox.core.TimerButtons

enum class LockMethod { SCREEN_TIMEOUT, DEVICE_ADMIN }

/** User preferences, stored in plain SharedPreferences (small, synchronous, no extra dependency). */
class AppSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // --- Timer ---
    var lastDurationMin: Int
        get() = prefs.getInt(KEY_DURATION, 30)
        set(value) = prefs.edit { putInt(KEY_DURATION, value) }

    /** Last time picked in clock mode as minute of day, -1 if never picked. */
    var lastClockMinute: Int
        get() = prefs.getInt(KEY_CLOCK_MINUTE, -1)
        set(value) = prefs.edit { putInt(KEY_CLOCK_MINUTE, value) }

    /** Whether the setup screen was last left in clock mode. */
    var clockMode: Boolean
        get() = prefs.getBoolean(KEY_CLOCK_MODE, false)
        set(value) = prefs.edit { putBoolean(KEY_CLOCK_MODE, value) }

    var presets: List<Int>
        get() = Presets.parse(prefs.getString(KEY_PRESETS, null))
        set(value) = prefs.edit { putString(KEY_PRESETS, Presets.format(value)) }

    /** Clock-time quick picks as minutes of the day. */
    var clockPresets: List<Int>
        get() = ClockPresets.parse(prefs.getString(KEY_CLOCK_PRESETS, null))
        set(value) = prefs.edit { putString(KEY_CLOCK_PRESETS, ClockPresets.format(value)) }

    /** Buttons in notification, widget and running screen (minutes, 0 = stop). */
    var timerButtons: List<Int>
        get() = TimerButtons.parse(prefs.getString(KEY_BUTTONS, null))
        set(value) = prefs.edit { putString(KEY_BUTTONS, TimerButtons.format(value)) }

    /** Re-post the notification when the user swipes it away (possible since Android 14). */
    var keepNotification: Boolean
        get() = prefs.getBoolean(KEY_KEEP_NOTIFICATION, true)
        set(value) = prefs.edit { putBoolean(KEY_KEEP_NOTIFICATION, value) }

    /** Notification text shows the minutes left instead of the end time. */
    var notificationMinutes: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_MINUTES, false)
        set(value) = prefs.edit { putBoolean(KEY_NOTIFICATION_MINUTES, value) }

    // --- End of timer ---
    var fadeEnabled: Boolean
        get() = prefs.getBoolean(KEY_FADE, true)
        set(value) = prefs.edit { putBoolean(KEY_FADE, value) }

    var fadeSeconds: Int
        get() = prefs.getInt(KEY_FADE_SECONDS, 60).coerceIn(MIN_FADE_S, MAX_FADE_S)
        set(value) = prefs.edit { putInt(KEY_FADE_SECONDS, value) }

    var restoreVolume: Boolean
        get() = prefs.getBoolean(KEY_RESTORE_VOLUME, true)
        set(value) = prefs.edit { putBoolean(KEY_RESTORE_VOLUME, value) }

    var lockEnabled: Boolean
        get() = prefs.getBoolean(KEY_LOCK, true)
        set(value) = prefs.edit { putBoolean(KEY_LOCK, value) }

    var lockMethod: LockMethod
        get() = runCatching { LockMethod.valueOf(prefs.getString(KEY_LOCK_METHOD, null)!!) }
            .getOrDefault(LockMethod.SCREEN_TIMEOUT)
        set(value) = prefs.edit { putString(KEY_LOCK_METHOD, value.name) }

    /** Darken the screen during the fade (needs "display over other apps"). */
    var dimScreen: Boolean
        get() = prefs.getBoolean(KEY_DIM, true)
        set(value) = prefs.edit { putBoolean(KEY_DIM, value) }

    // --- Still awake? ---
    var shakeEnabled: Boolean
        get() = prefs.getBoolean(KEY_SHAKE, true)
        set(value) = prefs.edit { putBoolean(KEY_SHAKE, value) }

    var awakeEnabled: Boolean
        get() = prefs.getBoolean(KEY_AWAKE, true)
        set(value) = prefs.edit { putBoolean(KEY_AWAKE, value) }

    /** Extension used by shake, "still awake?" and the quick settings tile. */
    var quickExtendMin: Int
        get() = prefs.getInt(KEY_QUICK_EXTEND, 10)
        set(value) = prefs.edit { putInt(KEY_QUICK_EXTEND, value) }

    /** Length of the window before the end in which shake / screen-on extend the timer. */
    var attentiveMin: Int
        get() = prefs.getInt(KEY_ATTENTIVE, 2)
        set(value) = prefs.edit { putInt(KEY_ATTENTIVE, value) }

    // --- Look ---
    var designStyle: String
        get() = prefs.getString(KEY_DESIGN, null) ?: ""
        set(value) = prefs.edit { putString(KEY_DESIGN, value) }

    var landscape: Boolean
        get() = prefs.getBoolean(KEY_LANDSCAPE, false)
        set(value) = prefs.edit { putBoolean(KEY_LANDSCAPE, value) }

    var batteryHintDismissed: Boolean
        get() = prefs.getBoolean(KEY_BATTERY_HINT, false)
        set(value) = prefs.edit { putBoolean(KEY_BATTERY_HINT, value) }

    val fadeMs: Long get() = if (fadeEnabled) fadeSeconds * 1000L else 0L

    /** The attentive window only matters if at least one of its features is on. */
    val attentiveMs: Long get() = if (shakeEnabled || awakeEnabled) attentiveMin * 60_000L else 0L

    companion object {
        const val MIN_FADE_S = 15
        const val MAX_FADE_S = 120

        private const val KEY_DURATION = "last_duration_min"
        private const val KEY_CLOCK_MINUTE = "last_clock_minute"
        private const val KEY_CLOCK_MODE = "clock_mode"
        private const val KEY_PRESETS = "presets"
        private const val KEY_CLOCK_PRESETS = "clock_presets"
        private const val KEY_BUTTONS = "timer_buttons"
        private const val KEY_KEEP_NOTIFICATION = "keep_notification"
        private const val KEY_NOTIFICATION_MINUTES = "notification_minutes"
        private const val KEY_FADE = "fade_enabled"
        private const val KEY_FADE_SECONDS = "fade_seconds"
        private const val KEY_RESTORE_VOLUME = "restore_volume"
        private const val KEY_LOCK = "lock_enabled"
        private const val KEY_LOCK_METHOD = "lock_method"
        private const val KEY_DIM = "dim_screen"
        private const val KEY_SHAKE = "shake_enabled"
        private const val KEY_AWAKE = "awake_enabled"
        private const val KEY_QUICK_EXTEND = "quick_extend_min"
        private const val KEY_ATTENTIVE = "attentive_min"
        private const val KEY_BATTERY_HINT = "battery_hint_dismissed"
        private const val KEY_LANDSCAPE = "landscape"
        private const val KEY_DESIGN = "design_style"
    }
}
