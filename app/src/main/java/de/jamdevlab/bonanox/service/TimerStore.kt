package de.jamdevlab.bonanox.service

import android.content.Context
import androidx.core.content.edit
import de.jamdevlab.bonanox.Surfaces
import de.jamdevlab.bonanox.core.TimerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Single source of truth for the timer state.
 *
 * The UI observes [state] (a StateFlow is like an observable variable: Compose redraws when it changes).
 * The state is also written to SharedPreferences so it survives if Android kills the app process
 * while the timer runs; the alarm then restarts the service, which reads the state back.
 */
object TimerStore {

    private val _state = MutableStateFlow<TimerState>(TimerState.Idle)
    val state: StateFlow<TimerState> = _state.asStateFlow()

    /** True while the volume is being faded out (for the UI hint). */
    val fading = MutableStateFlow(false)

    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val p = prefs(context)
        val start = p.getLong(KEY_START, 0)
        val end = p.getLong(KEY_END, 0)
        // A timer that ended long ago (e.g. the phone was rebooted) must not suddenly pause and lock
        // when the app is opened the next day, so it is dropped.
        val stale = end < System.currentTimeMillis() - STALE_AFTER_MS
        _state.value = if (end > start && start > 0 && !stale) TimerState.Running(start, end) else TimerState.Idle
    }

    private const val STALE_AFTER_MS = 2 * 60_000L

    fun set(context: Context, newState: TimerState) {
        _state.value = newState
        prefs(context).edit {
            when (newState) {
                // Only its own keys: the service keeps the pre-fade volume in the same file.
                TimerState.Idle -> remove(KEY_START).remove(KEY_END)
                is TimerState.Running -> putLong(KEY_START, newState.startedAt).putLong(KEY_END, newState.endAt)
            }
        }
        // Widget, quick settings tile etc. show the state too.
        Surfaces.refresh(context)
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("timer", Context.MODE_PRIVATE)

    private const val KEY_START = "started_at"
    private const val KEY_END = "end_at"
}
