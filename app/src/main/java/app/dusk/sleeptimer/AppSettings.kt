package app.dusk.sleeptimer

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

enum class LockMethod { SCREEN_TIMEOUT, DEVICE_ADMIN }

/** User preferences, stored in plain SharedPreferences (small, synchronous, no extra dependency). */
class AppSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var lastDurationMin: Int
        get() = prefs.getInt(KEY_DURATION, 30)
        set(value) = prefs.edit { putInt(KEY_DURATION, value) }

    var fadeEnabled: Boolean
        get() = prefs.getBoolean(KEY_FADE, true)
        set(value) = prefs.edit { putBoolean(KEY_FADE, value) }

    var fadeSeconds: Int
        get() = prefs.getInt(KEY_FADE_SECONDS, 60)
        set(value) = prefs.edit { putInt(KEY_FADE_SECONDS, value) }

    var lockEnabled: Boolean
        get() = prefs.getBoolean(KEY_LOCK, true)
        set(value) = prefs.edit { putBoolean(KEY_LOCK, value) }

    var lockMethod: LockMethod
        get() = runCatching { LockMethod.valueOf(prefs.getString(KEY_LOCK_METHOD, null)!!) }
            .getOrDefault(LockMethod.SCREEN_TIMEOUT)
        set(value) = prefs.edit { putString(KEY_LOCK_METHOD, value.name) }

    var dynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        set(value) = prefs.edit { putBoolean(KEY_DYNAMIC_COLOR, value) }

    val fadeMs: Long get() = if (fadeEnabled) fadeSeconds * 1000L else 0L

    private companion object {
        const val KEY_DURATION = "last_duration_min"
        const val KEY_FADE = "fade_enabled"
        const val KEY_FADE_SECONDS = "fade_seconds"
        const val KEY_LOCK = "lock_enabled"
        const val KEY_LOCK_METHOD = "lock_method"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
    }
}
