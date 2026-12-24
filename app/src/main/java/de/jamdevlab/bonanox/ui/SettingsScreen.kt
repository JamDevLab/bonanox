package de.jamdevlab.bonanox.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.core.net.toUri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.jamdevlab.bonanox.LockMethod
import de.jamdevlab.bonanox.R
import de.jamdevlab.bonanox.core.ClockPresets
import de.jamdevlab.bonanox.core.Presets
import de.jamdevlab.bonanox.formatMinuteOfDay
import de.jamdevlab.bonanox.service.TimerService
import kotlin.math.roundToInt
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onGloballyPositioned

private fun DesignStyle.label() = when (this) {
    DesignStyle.NIGHT -> R.string.design_night
    DesignStyle.AMOLED -> R.string.design_amoled
    DesignStyle.AMBER -> R.string.design_amber
    DesignStyle.MONO -> R.string.design_mono
    DesignStyle.MATERIAL_YOU -> R.string.design_material_you
}

/** Public source code. */
const val SOURCE_URL = "https://github.com/JamDevLab/bonanox"

private fun Context.openUrl(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    model: SettingsModel,
    adminActive: Boolean,
    onRemoveAdmin: () -> Unit,
    onRequestAdmin: () -> Unit,
    overlayAllowed: Boolean,
    onRequestOverlay: () -> Unit,
    onBack: () -> Unit,
    scrollToEndSection: Boolean = false,
) {
    // The system back gesture closes the settings instead of the app.
    BackHandler(onBack = onBack)
    val scroll = rememberScrollState()
    // Position of the "when the timer ends" section, known after the first layout pass.
    var endSectionY by remember { mutableIntStateOf(-1) }
    var scrolled by rememberSaveable { mutableStateOf(!scrollToEndSection) }
    LaunchedEffect(endSectionY) {
        if (!scrolled && endSectionY >= 0) {
            scroll.animateScrollTo(endSectionY)
            scrolled = true
        }
    }
    val context = LocalContext.current
    var showAddPreset by rememberSaveable { mutableStateOf(false) }
    var showAddClockPreset by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        // A transparent container has no matching content color, so text would fall back to black.
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                Section(stringResource(R.string.section_timer)) {
                    Label(stringResource(R.string.setting_presets), stringResource(R.string.setting_presets_desc))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        model.presets.forEach { minutes ->
                            InputChip(
                                selected = false,
                                onClick = { model.removePreset(minutes) },
                                label = { Text(stringResource(R.string.minutes_only, minutes), style = TabularStyle) },
                                trailingIcon = if (model.presets.size > 1) {
                                    { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.remove), Modifier.size(18.dp)) }
                                } else null,
                                shape = CircleShape,
                            )
                        }
                        if (model.presets.size < Presets.MAX_COUNT) {
                            AssistChip(
                                onClick = { showAddPreset = true },
                                label = { Text(stringResource(R.string.add)) },
                                leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, Modifier.size(18.dp)) },
                                shape = CircleShape,
                            )
                        }
                    }
                }

                Section(stringResource(R.string.mode_clock)) {
                    Label(stringResource(R.string.setting_clock_presets), stringResource(R.string.setting_clock_presets_desc))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        model.clockPresets.forEach { minuteOfDay ->
                            InputChip(
                                selected = false,
                                onClick = { model.removeClockPreset(minuteOfDay) },
                                label = { Text(context.formatMinuteOfDay(minuteOfDay), style = TabularStyle) },
                                trailingIcon = if (model.clockPresets.size > 1) {
                                    { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.remove), Modifier.size(18.dp)) }
                                } else null,
                                shape = CircleShape,
                            )
                        }
                        if (model.clockPresets.size < ClockPresets.MAX_COUNT) {
                            AssistChip(
                                onClick = { showAddClockPreset = true },
                                label = { Text(stringResource(R.string.add)) },
                                leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, Modifier.size(18.dp)) },
                                shape = CircleShape,
                            )
                        }
                    }
                }

                Section(stringResource(R.string.section_buttons)) {
                    Label(stringResource(R.string.setting_buttons), stringResource(R.string.setting_buttons_desc))
                    model.timerButtons.forEachIndexed { i, minutes ->
                        StepperRow(
                            title = stringResource(R.string.setting_button_n, i + 1),
                            value = TimerService.buttonLabel(context, minutes),
                            onMinus = { model.stepButton(i, up = false) },
                            onPlus = { model.stepButton(i, up = true) },
                        )
                    }
                    SwitchRow(
                        stringResource(R.string.setting_keep_notification), stringResource(R.string.setting_keep_notification_desc),
                        model.keepNotification,
                    ) { model.keepNotification = it }
                    SwitchRow(
                        stringResource(R.string.setting_notification_minutes), stringResource(R.string.setting_notification_minutes_desc),
                        model.notificationMinutes,
                    ) { model.notificationMinutes = it }
                }

                Section(
                    stringResource(R.string.section_end),
                    Modifier.onGloballyPositioned { endSectionY = it.positionInParent().y.toInt() },
                ) {
                    SwitchRow(stringResource(R.string.setting_fade), stringResource(R.string.setting_fade_desc), model.fadeEnabled) {
                        model.fadeEnabled = it
                    }
                    AnimatedVisibility(model.fadeEnabled) {
                        Column(Modifier.padding(bottom = 8.dp)) {
                            Text(
                                stringResource(R.string.setting_fade_duration, model.fadeSeconds),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                value = model.fadeSeconds.toFloat(),
                                onValueChange = { model.fadeSeconds = (it / 15f).roundToInt() * 15 },
                                valueRange = 15f..120f,
                                steps = 6,
                            )
                        }
                    }
                    SwitchRow(
                        stringResource(R.string.setting_restore_volume), stringResource(R.string.setting_restore_volume_desc),
                        model.restoreVolume,
                    ) { model.restoreVolume = it }
                    OverlaySwitchRow(
                        stringResource(R.string.setting_dim), stringResource(R.string.setting_dim_desc),
                        model.dimScreen, overlayAllowed, onRequestOverlay,
                    ) { model.dimScreen = it }
                    SwitchRow(stringResource(R.string.setting_lock), stringResource(R.string.setting_lock_desc), model.lockEnabled) {
                        model.lockEnabled = it
                    }
                    AnimatedVisibility(model.lockEnabled) {
                        Column {
                            RadioRow(
                                stringResource(R.string.lock_timeout), stringResource(R.string.lock_timeout_desc),
                                model.lockMethod == LockMethod.SCREEN_TIMEOUT,
                            ) { model.lockMethod = LockMethod.SCREEN_TIMEOUT }
                            RadioRow(
                                stringResource(R.string.lock_admin), stringResource(R.string.lock_admin_desc),
                                model.lockMethod == LockMethod.DEVICE_ADMIN,
                            ) { model.lockMethod = LockMethod.DEVICE_ADMIN }
                            AnimatedVisibility(model.lockMethod == LockMethod.SCREEN_TIMEOUT) {
                                SwitchRow(
                                    stringResource(R.string.setting_admin_fallback), stringResource(R.string.setting_admin_fallback_desc),
                                    adminActive,
                                ) { on -> if (on) onRequestAdmin() else onRemoveAdmin() }
                            }
                        }
                    }
                }

                Section(stringResource(R.string.section_awake)) {
                    SwitchRow(stringResource(R.string.setting_shake), stringResource(R.string.setting_shake_desc), model.shakeEnabled) {
                        model.shakeEnabled = it
                    }
                    SwitchRow(stringResource(R.string.setting_awake), stringResource(R.string.setting_awake_desc), model.awakeEnabled) {
                        model.awakeEnabled = it
                    }
                    StepperRow(
                        title = stringResource(R.string.setting_quick_extend),
                        description = stringResource(R.string.setting_quick_extend_desc),
                        value = stringResource(R.string.plus_minutes, model.quickExtendMin),
                        onMinus = { model.quickExtendMin = (model.quickExtendMin - 5).coerceAtLeast(5) },
                        onPlus = { model.quickExtendMin = (model.quickExtendMin + 5).coerceAtMost(60) },
                        minusEnabled = model.quickExtendMin > 5,
                        plusEnabled = model.quickExtendMin < 60,
                    )
                    StepperRow(
                        title = stringResource(R.string.setting_window),
                        description = stringResource(R.string.setting_window_desc),
                        value = stringResource(R.string.minutes_only, model.attentiveMin),
                        onMinus = { model.attentiveMin = (model.attentiveMin - 1).coerceAtLeast(1) },
                        onPlus = { model.attentiveMin = (model.attentiveMin + 1).coerceAtMost(15) },
                        minusEnabled = model.attentiveMin > 1,
                        plusEnabled = model.attentiveMin < 15,
                    )
                }

                Section(stringResource(R.string.section_look)) {
                    Label(stringResource(R.string.setting_design), null)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        DesignStyle.entries.filter { it.isAvailable }.forEach { style ->
                            FilterChip(
                                selected = model.designStyle == style,
                                onClick = { model.designStyle = style },
                                label = { Text(stringResource(style.label())) },
                                shape = CircleShape,
                            )
                        }
                    }
                    SwitchRow(
                        stringResource(R.string.setting_landscape), stringResource(R.string.setting_landscape_desc),
                        model.landscape,
                    ) { model.landscape = it }
                }

                if (Build.VERSION.SDK_INT >= 33) {
                    Section(stringResource(R.string.section_language)) {
                        // Changing the language recreates the activity automatically.
                        var current by rememberSaveable { mutableStateOf(AppLanguage.current(context)) }
                        AppLanguage.entries.forEach { lang ->
                            RadioRow(stringResource(lang.label), null, current == lang) {
                                current = lang
                                AppLanguage.apply(context, lang)
                            }
                        }
                    }
                }

                Section(stringResource(R.string.section_about)) {
                    val version = remember {
                        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
                    }
                    Text(
                        stringResource(R.string.about_version, stringResource(R.string.app_name), version),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Text(
                        stringResource(R.string.about_text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { context.openUrl(SOURCE_URL) }) { Text(stringResource(R.string.about_source)) }
                        OutlinedButton(onClick = { context.openUrl("$SOURCE_URL/blob/main/LICENSE") }) {
                            Text(stringResource(R.string.about_license))
                        }
                    }
                }

                if (adminActive) {
                    Section(stringResource(R.string.lock_admin)) {
                        Text(
                            stringResource(R.string.remove_admin_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        OutlinedButton(onClick = onRemoveAdmin, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.remove_admin))
                        }
                    }
                }
            }
        }
    }

    if (showAddClockPreset) {
        ClockTimePickerDialog(
            title = stringResource(R.string.setting_clock_presets),
            initialMinuteOfDay = 23 * 60,
            onConfirm = {
                model.addClockPreset(it)
                showAddClockPreset = false
            },
            onDismiss = { showAddClockPreset = false },
        )
    }

    if (showAddPreset) {
        AddPresetDialog(
            onAdd = {
                model.addPreset(it)
                showAddPreset = false
            },
            onDismiss = { showAddPreset = false },
        )
    }
}

@Composable
private fun AddPresetDialog(onAdd: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val minutes = text.toIntOrNull()
    val valid = minutes != null && minutes in 1..Presets.MAX_MINUTES
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_preset)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { new -> text = new.filter(Char::isDigit).take(4) },
                label = { Text(stringResource(R.string.minutes_short)) },
                singleLine = true,
                isError = text.isNotEmpty() && !valid,
                // Shows the number keyboard.
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(onClick = { minutes?.let(onAdd) }, enabled = valid) { Text(stringResource(R.string.add)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** A titled card that groups related settings. */
@Composable
private fun Section(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
private fun Label(title: String, description: String?) {
    Column(Modifier.padding(top = 8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (description != null) {
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Title on the left, "[−] value [+]" on the right. */
@Composable
private fun StepperRow(
    title: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    description: String? = null,
    minusEnabled: Boolean = true,
    plusEnabled: Boolean = true,
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (description != null) {
                Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        FilledTonalIconButton(onClick = onMinus, enabled = minusEnabled, modifier = Modifier.size(40.dp)) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
        Text(
            value,
            style = MaterialTheme.typography.titleMedium.merge(TabularStyle),
            modifier = Modifier.widthIn(min = 76.dp).padding(horizontal = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        FilledTonalIconButton(onClick = onPlus, enabled = plusEnabled, modifier = Modifier.size(40.dp)) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** The whole row is clickable (`toggleable`), not just the small switch – bigger touch target. */
/** Switch for a feature that needs "display over other apps": shows as off until the permission is granted. */
@Composable
private fun OverlaySwitchRow(
    title: String,
    description: String,
    enabled: Boolean,
    overlayAllowed: Boolean,
    onRequestOverlay: () -> Unit,
    onChange: (Boolean) -> Unit,
) {
    SwitchRow(
        title,
        if (overlayAllowed) description else description + " " + stringResource(R.string.overlay_needed),
        enabled && overlayAllowed,
    ) { on ->
        onChange(on)
        if (on && !overlayAllowed) onRequestOverlay()
    }
}

@Composable
private fun SwitchRow(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun RadioRow(title: String, description: String?, selected: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (description != null) {
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
