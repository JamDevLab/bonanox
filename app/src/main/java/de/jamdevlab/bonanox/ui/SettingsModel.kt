package de.jamdevlab.bonanox.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import de.jamdevlab.bonanox.AppSettings
import de.jamdevlab.bonanox.Surfaces
import de.jamdevlab.bonanox.core.ClockPresets
import de.jamdevlab.bonanox.core.Presets
import de.jamdevlab.bonanox.core.TimerButtons
import de.jamdevlab.bonanox.service.TimerService
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * Compose-observable view of [AppSettings].
 *
 * Each property is a Kotlin "delegated property" (`by persisted(...)`): reading it reads a Compose
 * state (so the UI redraws on change), writing it updates the state AND saves to SharedPreferences.
 */
class SettingsModel(private val s: AppSettings, context: Context) {
    private val app = context.applicationContext

    var lastDurationMin by persisted(s.lastDurationMin) { s.lastDurationMin = it; Surfaces.refresh(app) }
    var lastClockMinute by persisted(s.lastClockMinute) { s.lastClockMinute = it }
    var clockMode by persisted(s.clockMode) { s.clockMode = it }
    var presets by persisted(s.presets) { s.presets = it; Surfaces.refresh(app) }
    var clockPresets by persisted(s.clockPresets) { s.clockPresets = it }
    var timerButtons by persisted(s.timerButtons) { s.timerButtons = it; Surfaces.refresh(app); TimerService.settingsChanged(app) }
    var keepNotification by persisted(s.keepNotification) { s.keepNotification = it; TimerService.settingsChanged(app) }
    var landscape by persisted(s.landscape) { s.landscape = it }
    var notificationMinutes by persisted(s.notificationMinutes) { s.notificationMinutes = it; TimerService.settingsChanged(app) }

    var fadeEnabled by persisted(s.fadeEnabled) { s.fadeEnabled = it; TimerService.settingsChanged(app) }
    var fadeSeconds by persisted(s.fadeSeconds) { s.fadeSeconds = it; TimerService.settingsChanged(app) }
    var restoreVolume by persisted(s.restoreVolume) { s.restoreVolume = it }
    var lockEnabled by persisted(s.lockEnabled) { s.lockEnabled = it }
    var lockMethod by persisted(s.lockMethod) { s.lockMethod = it }
    var dimScreen by persisted(s.dimScreen) { s.dimScreen = it }

    var shakeEnabled by persisted(s.shakeEnabled) { s.shakeEnabled = it; TimerService.settingsChanged(app) }
    var awakeEnabled by persisted(s.awakeEnabled) { s.awakeEnabled = it; TimerService.settingsChanged(app) }
    var quickExtendMin by persisted(s.quickExtendMin) { s.quickExtendMin = it }
    var attentiveMin by persisted(s.attentiveMin) { s.attentiveMin = it; TimerService.settingsChanged(app) }

    var designStyle by persisted(DesignStyle.fromName(s.designStyle)) { s.designStyle = it.name }
    var batteryHintDismissed by persisted(s.batteryHintDismissed) { s.batteryHintDismissed = it }

    fun addPreset(minutes: Int) {
        presets = Presets.normalize(presets + minutes)
    }

    fun removePreset(minutes: Int) {
        if (presets.size > 1) presets = presets - minutes
    }

    fun addClockPreset(minuteOfDay: Int) {
        clockPresets = ClockPresets.normalize(clockPresets + minuteOfDay)
    }

    fun removeClockPreset(minuteOfDay: Int) {
        if (clockPresets.size > 1) clockPresets = clockPresets - minuteOfDay
    }

    fun stepButton(index: Int, up: Boolean) {
        timerButtons = timerButtons.toMutableList().also { it[index] = TimerButtons.step(it[index], up) }
    }
}

private fun <T> persisted(initial: T, save: (T) -> Unit) = object : ReadWriteProperty<Any?, T> {
    private val state = mutableStateOf(initial)
    override fun getValue(thisRef: Any?, property: KProperty<*>): T = state.value
    override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        state.value = value
        save(value)
    }
}
