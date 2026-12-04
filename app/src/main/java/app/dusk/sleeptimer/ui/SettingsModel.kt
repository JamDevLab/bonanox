package app.dusk.sleeptimer.ui

import androidx.compose.runtime.mutableStateOf
import app.dusk.sleeptimer.AppSettings
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * Compose-observable view of [AppSettings].
 *
 * Each property is a Kotlin "delegated property" (`by persisted(...)`): reading it reads a Compose
 * state (so the UI redraws on change), writing it updates the state AND saves to SharedPreferences.
 */
class SettingsModel(private val s: AppSettings) {
    var lastDurationMin by persisted(s.lastDurationMin) { s.lastDurationMin = it }
    var fadeEnabled by persisted(s.fadeEnabled) { s.fadeEnabled = it }
    var fadeSeconds by persisted(s.fadeSeconds) { s.fadeSeconds = it }
    var lockEnabled by persisted(s.lockEnabled) { s.lockEnabled = it }
    var lockMethod by persisted(s.lockMethod) { s.lockMethod = it }
    var dynamicColor by persisted(s.dynamicColor) { s.dynamicColor = it }
}

private fun <T> persisted(initial: T, save: (T) -> Unit) = object : ReadWriteProperty<Any?, T> {
    private val state = mutableStateOf(initial)
    override fun getValue(thisRef: Any?, property: KProperty<*>): T = state.value
    override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        state.value = value
        save(value)
    }
}
