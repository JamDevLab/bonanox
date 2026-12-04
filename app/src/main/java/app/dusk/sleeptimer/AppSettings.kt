package app.dusk.sleeptimer

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import app.dusk.sleeptimer.core.Presets
import app.dusk.sleeptimer.core.TimerButtons

enum class LockMethod { SCREEN_TIMEOUT, DEVICE_ADMIN }

/** User preferences, stored in plain SharedPreferences (small, synchronous, no extra dependency). */
class AppSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // --- Timer ---
    var lastDurationMin: Int
        get() = prefs.getInt(KEY_DURATION, 30)
        set(value) = prefs.edit { putInt(KEY_DURATION, value) }

    var presets: List<Int>
        get() = Presets.parse(prefs.getString(KEY_PRESETS, null))
        set(value) = prefs.edit { putString(KEY_PRESETS, Presets.format(value)) }

    /** One full turn of the dial, in minutes. */
    var dialMaxMin: Int
        get() = prefs.getInt(KEY_DIAL_MAX, 120)
        set(value) = prefs.edit { putInt(KEY_DIAL_MAX, value) }

    /** Buttons in notification, widget and running screen (minutes, 0 = stop). */
    var timerButtons: List<Int>
        get() = TimerButtons.parse(prefs.getString(KEY_BUTTONS, null))
        set(value) = prefs.edit { putString(KEY_BUTTONS, TimerButtons.format(value)) }

    // --- End of timer ---
    var fadeEnabled: Boolean
        get() = prefs.getBoolean(KEY_FADE, true)
        set(value) = prefs.edit { putBoolean(KEY_FADE, value) }

    var fadeSeconds: Int
        get() = prefs.getInt(KEY_FADE_SECONDS, 60)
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
    var dynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        set(value) = prefs.edit { putBoolean(KEY_DYNAMIC_COLOR, value) }

    val fadeMs: Long get() = if (fadeEnabled) fadeSeconds * 1000L else 0L

    /** The attentive window only matters if at least one of its features is on. */
    val attentiveMs: Long get() = if (shakeEnabled || awakeEnabled) attentiveMin * 60_000L else 0L

    private companion object {
        const val KEY_DURATION = "last_duration_min"
        const val KEY_PRESETS = "presets"
        const val KEY_DIAL_MAX = "dial_max_min"
        const val KEY_BUTTONS = "timer_buttons"
        const val KEY_FADE = "fade_enabled"
        const val KEY_FADE_SECONDS = "fade_seconds"
        const val KEY_RESTORE_VOLUME = "restore_volume"
        const val KEY_LOCK = "lock_enabled"
        const val KEY_LOCK_METHOD = "lock_method"
        const val KEY_SHAKE = "shake_enabled"
        const val KEY_AWAKE = "awake_enabled"
        const val KEY_QUICK_EXTEND = "quick_extend_min"
        const val KEY_ATTENTIVE = "attentive_min"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
    }
}
