package de.jamdevlab.bonanox.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ScaffoldDefaults
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import de.jamdevlab.bonanox.AppSettings
import de.jamdevlab.bonanox.R
import de.jamdevlab.bonanox.core.DialMath
import de.jamdevlab.bonanox.core.TimeCalc
import de.jamdevlab.bonanox.core.TimerButtons
import de.jamdevlab.bonanox.core.TimerState
import de.jamdevlab.bonanox.formatClock
import de.jamdevlab.bonanox.formatMinuteOfDay
import de.jamdevlab.bonanox.lock.ScreenLocker
import de.jamdevlab.bonanox.lock.ScreenOverlay
import de.jamdevlab.bonanox.service.TimerService
import de.jamdevlab.bonanox.service.TimerStore
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.ZoneId
import java.time.Instant
import kotlin.math.ceil
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.Dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Draw behind the status and navigation bars; our dark background continues under them.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val model = SettingsModel(AppSettings(this), this)
        // If the process was restarted while a timer runs, make sure the service is attached again.
        if (TimerStore.state.value is TimerState.Running) TimerService.resume(this)
        setContent {
            LaunchedEffect(model.landscape) {
                requestedOrientation = if (model.landscape) ActivityInfo.SCREEN_ORIENTATION_USER
                    else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            BonaNoxTheme(style = model.designStyle) {
                HomeScreen(model)
            }
        }
    }
}

private enum class Mode { DURATION, CLOCK }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(model: SettingsModel, previewIssues: List<SetupIssue>? = null) {
    val context = LocalContext.current
    val state by TimerStore.state.collectAsStateWithLifecycle()
    val fading by TimerStore.fading.collectAsStateWithLifecycle()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    // Opened from "when the timer ends": scroll straight to that section.
    var settingsAtEnd by rememberSaveable { mutableStateOf(false) }

    // "now" ticks a few times per second so countdowns and "until 23:41" stay current.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(250)
        }
    }

    // Permissions can change in system settings, so re-check every time the app is resumed.
    var resumeCount by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        resumeCount++
        onPauseOrDispose { }
    }
    val issues = remember(resumeCount, model.lockEnabled, model.lockMethod, model.batteryHintDismissed) {
        // Screenshots pass a fixed list, the real app asks the system.
        previewIssues ?: findSetupIssues(context, model.lockEnabled, model.lockMethod, model.batteryHintDismissed)
    }
    val adminActive = remember(resumeCount, showSettings) { ScreenLocker.isAdminActive(context) }
    val overlayAllowed = remember(resumeCount, showSettings) { ScreenOverlay.canDraw(context) }

    // Only the setup hint may lead to the system settings; starting a timer must not leave the app.
    var fromHint by remember { mutableStateOf(false) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        resumeCount++
        if (!granted && fromHint) {
            // Denied twice: Android no longer shows the dialog, so send the user to the settings page.
            context.safeStart(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            )
        }
    }
    val adminRequest = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { resumeCount++ }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (showSettings) {
            SettingsScreen(
                model = model,
                adminActive = adminActive,
                onRemoveAdmin = {
                    ScreenLocker.removeAdmin(context)
                    resumeCount++
                },
                onRequestAdmin = {
                    adminRequest.launch(ScreenLocker.requestAdminIntent(context, context.getString(R.string.admin_explanation)))
                },
                overlayAllowed = overlayAllowed,
                onRequestOverlay = { context.safeStart(ScreenOverlay.permissionIntent(context)) },
                onBack = { showSettings = false },
                scrollToEndSection = settingsAtEnd,
            )
            return@Box
        }
        val wide = model.landscape && LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        val openSettings = { settingsAtEnd = false; showSettings = true }
        Scaffold(
            contentWindowInsets = if (wide) WindowInsets.safeDrawing else ScaffoldDefaults.contentWindowInsets,
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            // A transparent container has no matching content color, so text would fall back to black.
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                // In landscape the height is needed for the controls; settings move next to the mode switch.
                if (!wide) TopAppBar(
                    title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge) },
                    actions = {
                        IconButton(onClick = openSettings) {
                            Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                )
            },
        ) { padding ->
          // BoxWithConstraints tells us the visible height. Inside a scrolling Column the height is
          // unbounded, so the setup panel gets a minimum height instead: it fills the screen (start
          // button at the bottom) but can still grow and scroll on small screens.
          BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val density = LocalDensity.current
            var cardsHeight by remember { mutableStateOf(0.dp) }
            val edgeTop = if (wide) 4.dp else 8.dp
            val edgeBottom = if (wide) 4.dp else 24.dp
            val panelMinHeight = (maxHeight - cardsHeight - (if (issues.isEmpty()) edgeTop else 24.dp) - edgeBottom).coerceAtLeast(0.dp)
            // Height of card + button below the dial. Both panels report it (same layout), so it is
            // known after the first frame no matter which one is shown.
            var bottomHeight by remember { mutableStateOf(0.dp) }
            // The dial is as large as the width allows, but shrinks on shorter screens so nothing
            // needs scrolling. Below 200 dp (e.g. landscape) the page scrolls instead.
            val dialSize = if (wide) {
                minOf((maxWidth.coerceAtMost(960.dp) - 56.dp) / 2, panelMinHeight - 8.dp).coerceAtLeast(160.dp)
            } else minOf(
                (maxWidth - 32.dp).coerceAtMost(480.dp) * 0.9f,
                panelMinHeight - ModeSwitchHeight - 24.dp - bottomHeight - 32.dp,
            ).coerceAtLeast(200.dp)
            val onBottomMeasured: (Int) -> Unit = { bottomHeight = with(density) { it.toDp() } }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = edgeBottom),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier.widthIn(max = 480.dp).onSizeChanged { cardsHeight = with(density) { it.height.toDp() } },
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    issues.forEach { issue ->
                        SetupCard(
                            issue = issue,
                            lockMethod = model.lockMethod,
                            onDismiss = if (issue == SetupIssue.BATTERY) {
                                { model.batteryHintDismissed = true }
                            } else null,
                            onAction = {
                                when (issue) {
                                    SetupIssue.NOTIFICATIONS ->
                                        if (Build.VERSION.SDK_INT >= 33) {
                                            fromHint = true
                                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    SetupIssue.EXACT_ALARM -> context.safeStart(exactAlarmIntent(context))
                                    SetupIssue.BATTERY -> context.safeStart(batteryIntent(context))
                                    SetupIssue.LOCK -> when (model.lockMethod) {
                                        de.jamdevlab.bonanox.LockMethod.SCREEN_TIMEOUT ->
                                            context.safeStart(ScreenLocker.writeSettingsIntent(context))
                                        de.jamdevlab.bonanox.LockMethod.DEVICE_ADMIN -> adminRequest.launch(
                                            ScreenLocker.requestAdminIntent(context, context.getString(R.string.admin_explanation))
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
                Spacer(Modifier.height(if (issues.isEmpty()) edgeTop else 24.dp))

                // AnimatedContent cross-fades between the two layouts when the timer starts or stops.
                // contentKey: only animate when switching between idle and running, not on every extension.
                AnimatedContent(
                    targetState = state,
                    contentKey = { it is TimerState.Running },
                    transitionSpec = {
                        if (targetState is TimerState.Running) {
                            // Start: the dial fades out quickly, then the running view fades in on the same
                            // spot. Sequential instead of overlapping, so two rings are never visible at once.
                            fadeIn(tween(250, delayMillis = 150)) togetherWith fadeOut(tween(150))
                        } else {
                            (fadeIn(tween(300, delayMillis = 100)) + scaleIn(tween(300, delayMillis = 100), initialScale = 0.96f)) togetherWith
                                fadeOut(tween(150))
                        }
                    },
                    label = "panel",
                ) { shown ->
                    if (shown is TimerState.Running) {
                        RunningPanel(shown, fading, now, model, wide, openSettings, dialSize, onBottomMeasured, Modifier.heightIn(min = panelMinHeight))
                    } else {
                        SetupPanel(
                            model, now, wide, openSettings, Modifier.heightIn(min = panelMinHeight),
                            dialSize = dialSize,
                            onBottomMeasured = onBottomMeasured,
                            onOpenSettings = { settingsAtEnd = true; showSettings = true },
                        ) { ms ->
                            if (Build.VERSION.SDK_INT >= 33 && SetupIssue.NOTIFICATIONS in issues) {
                                fromHint = false
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            TimerService.start(context, ms)
                        }
                    }
                }
            }
          }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetupPanel(
    model: SettingsModel,
    now: Long,
    wide: Boolean,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    dialSize: Dp,
    onBottomMeasured: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onStart: (Long) -> Unit,
) {
    val context = LocalContext.current
    val zone = ZoneId.systemDefault()
    // Mode, duration and clock time are remembered as soon as they change, not only on start.
    var mode by rememberSaveable { mutableStateOf(if (model.clockMode) Mode.CLOCK else Mode.DURATION) }
    var minutes by rememberSaveable { mutableIntStateOf(model.lastDurationMin.coerceIn(1, DialMath.MAX_MINUTES)) }
    // Clock mode: last picked time, or 30 minutes from now rounded up to 5 minutes. Stored as minute of day.
    var clockMinuteOfDay by rememberSaveable {
        val t = LocalTime.now().plusMinutes(30)
        mutableIntStateOf(model.lastClockMinute.takeIf { it in 0 until 24 * 60 }
            ?: ((((t.hour * 60 + t.minute) + 4) / 5 * 5) % (24 * 60)))
    }
    // Saving also refreshes widget and shortcuts, so wait until the dial rests: every change restarts
    // this effect and cancels the pending delay (a simple debounce).
    LaunchedEffect(minutes) {
        delay(400)
        if (model.lastDurationMin != minutes) model.lastDurationMin = minutes
    }
    LaunchedEffect(clockMinuteOfDay) {
        delay(400)
        if (model.lastClockMinute != clockMinuteOfDay) model.lastClockMinute = clockMinuteOfDay
    }
    var showPicker by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val clockTime = LocalTime.of(clockMinuteOfDay / 60, clockMinuteOfDay % 60)

    PanelLayout(wide, modifier, top = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        SingleChoiceSegmentedButtonRow(Modifier.weight(1f)) {
            Mode.entries.forEachIndexed { i, m ->
                SegmentedButton(
                    selected = mode == m,
                    onClick = { mode = m; model.clockMode = m == Mode.CLOCK },
                    shape = SegmentedButtonDefaults.itemShape(i, Mode.entries.size),
                ) { Text(stringResource(if (m == Mode.DURATION) R.string.mode_duration else R.string.mode_clock)) }
            }
        }
        if (wide) SettingsButton(onSettings)
      }
    }, dial = {
        val dialModifier = Modifier.size(dialSize)
        if (mode == Mode.DURATION) {
            DurationDial(minutes = minutes, onMinutesChange = { minutes = it }, modifier = dialModifier) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Below an hour "45 min", above "1:25 h".
                    Text(
                        if (minutes < 60) "$minutes" else TimeCalc.formatHoursMinutes(minutes),
                        style = MaterialTheme.typography.displayLarge,
                    )
                    Text(stringResource(if (minutes < 60) R.string.minutes_short else R.string.hours_short),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.until_clock, context.formatClock(now + minutes * 60_000L)),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        } else {
            val nowMinute = Instant.ofEpochMilli(now).atZone(zone).toLocalTime().let { it.hour * 60 + it.minute }
            ClockDial(
                minuteOfDay = clockMinuteOfDay,
                nowMinuteOfDay = nowMinute,
                onChange = { clockMinuteOfDay = it },
                modifier = dialModifier,
            ) {
                // Tapping the time opens the picker for an exact value.
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.large)
                        .clickable { showPicker = true }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    // A bit smaller than in duration mode, so it fits between the 9 and the 3 of the face.
                    // "11:30 PM" is wider still, so it gets a smaller size.
                    Text(
                        context.formatMinuteOfDay(clockMinuteOfDay),
                        style = if (DateFormat.is24HourFormat(context)) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.in_duration, formatDuration(TimeCalc.millisUntil(now, clockTime, zone))),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(stringResource(R.string.tap_to_change), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

    }) {
        // RunningPanel builds the same card (label, 48dp row, divider, end actions) and a 64dp button,
        // so the free space splits the same way and the ring appears exactly where the dial was.
        Column(Modifier.onSizeChanged { onBottomMeasured(it.height) }) {
          // Presets and "when the timer ends" share one tonal card: Material 3 groups related
          // controls with a surface color instead of empty space.
          Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.fillMaxWidth().padding(if (wide) 12.dp else 16.dp)) {
                CardLabel(stringResource(R.string.setting_presets))
                if (mode == Mode.DURATION) {
                    PresetRow(model.presets, selected = minutes, label = { "$it" }) { minutes = it }
                } else {
                    PresetRow(model.clockPresets, selected = clockMinuteOfDay, label = context::formatMinuteOfDay) { clockMinuteOfDay = it }
                }
                HorizontalDivider(Modifier.padding(vertical = if (wide) 8.dp else 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                EndActions(model, wide, onClick = onOpenSettings)
            }
          }
          Spacer(Modifier.height(if (wide) 8.dp else 16.dp))
        Button(
            onClick = {
                val ms = if (mode == Mode.DURATION) {
                    model.lastDurationMin = minutes
                    minutes * 60_000L
                } else {
                    TimeCalc.millisUntil(System.currentTimeMillis(), clockTime, zone).coerceAtLeast(60_000L)
                }
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onStart(ms)
            },
            modifier = Modifier.fillMaxWidth().height(if (wide) 48.dp else 64.dp),
            shape = CircleShape,
            contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.start_timer), style = MaterialTheme.typography.titleMedium)
        }
        }
    }

    if (showPicker) {
        ClockTimePickerDialog(
            title = stringResource(R.string.choose_time),
            initialMinuteOfDay = clockMinuteOfDay,
            onConfirm = { clockMinuteOfDay = it; showPicker = false },
            onDismiss = { showPicker = false },
        )
    }
}

@Composable
private fun RunningPanel(
    state: TimerState.Running,
    fading: Boolean,
    now: Long,
    model: SettingsModel,
    wide: Boolean,
    onSettings: () -> Unit,
    dialSize: Dp,
    onBottomMeasured: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val buttons = model.timerButtons
    val context = LocalContext.current
    // Smoothly animate the ring when the timer is extended (progress jumps up).
    val progress by animateFloatAsState(state.progress(now), label = "progress")

    // Intro right after starting: the ring winds up clockwise, then the countdown and the buttons
    // follow slightly staggered. One value 0..1 drives all three; each part uses its own slice of it.
    // When the app is opened later while a timer runs, everything is shown right away.
    val intro = remember { Animatable(if (now - state.startedAt < INTRO_WINDOW_MS) 0f else 1f) }
    LaunchedEffect(Unit) { intro.animateTo(1f, tween(INTRO_MS, easing = LinearEasing)) }
    val ringT = introSlice(intro.value, 0f, 0.7f)
    val textT = introSlice(intro.value, 0.35f, 0.75f)
    val buttonsT = introSlice(intro.value, 0.5f, 1f)

    // Same top height, ring size and bottom layout as SetupPanel, so the ring stays in place on start.
    PanelLayout(wide, modifier, top = {
        Box(Modifier.fillMaxWidth().height(ModeSwitchHeight), contentAlignment = Alignment.CenterEnd) {
            if (wide) SettingsButton(onSettings)
        }
    }, dial = {
        ProgressRing(progress * ringT, Modifier.size(dialSize)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = textT; scaleX = 0.9f + 0.1f * textT; scaleY = scaleX },
            ) {
                Text(TimeCalc.formatRemaining(state.remainingMs(now)), style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.ends_at, context.formatClock(state.endAt)),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AnimatedVisibility(fading) {
                    Text(
                        stringResource(R.string.fading_hint),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }) {
        Column(
            Modifier
                .onSizeChanged { onBottomMeasured(it.height) }
                .graphicsLayer { alpha = buttonsT; translationY = (1f - buttonsT) * 24.dp.toPx() },
        ) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.fillMaxWidth().padding(if (wide) 12.dp else 16.dp)) {
                    CardLabel(stringResource(R.string.adjust_timer))
                    // Same 48dp height as the preset chips row in SetupPanel.
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // The stop button always exists below, so only the time buttons are shown here.
                        buttons.filter { it != TimerButtons.STOP }.forEach { m ->
                            FilledTonalButton(
                                onClick = { TimerService.adjust(context, m * TimerService.MINUTE) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = CircleShape,
                            ) { Text(TimerService.buttonLabel(context, m), style = MaterialTheme.typography.titleSmall) }
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = if (wide) 8.dp else 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    EndActions(model, wide, onClick = null)
                }
            }
            Spacer(Modifier.height(if (wide) 8.dp else 16.dp))
            // Same size and place as the start button.
            OutlinedButton(
                onClick = { TimerService.cancel(context) },
                modifier = Modifier.fillMaxWidth().height(if (wide) 48.dp else 64.dp),
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text(stringResource(R.string.stop), style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
    }
}

private const val INTRO_MS = 1100
private const val INTRO_WINDOW_MS = 3_000L

/** Height of the Duration/Clock switch: segmented buttons are 40 dp but get a 48 dp minimum touch target. */
private val ModeSwitchHeight = 48.dp

/** Maps the overall intro progress to one part's progress (0..1 between start and end), eased. */
private fun introSlice(t: Float, start: Float, end: Float): Float =
    FastOutSlowInEasing.transform(((t - start) / (end - start)).coerceIn(0f, 1f))

@Composable
private fun formatDuration(ms: Long): String {
    val totalMin = ceil(ms / 60_000.0).toInt()
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) stringResource(R.string.hours_minutes, h, m) else stringResource(R.string.minutes_only, m)
}

private fun android.content.Context.safeStart(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Some vendor ROMs lack a settings page; fall back to the app info page.
        startActivity(appInfoIntent(this))
    }
}


/** One line of preset chips that scrolls sideways instead of wrapping, so the layout height stays fixed. */
@Composable
private fun PresetRow(presets: List<Int>, selected: Int, label: (Int) -> String, onSelect: (Int) -> Unit) {
    // The Box centers the row while it fits; once wider than the card it scrolls.
    // 48dp like the adjust buttons row in RunningPanel, which keeps both panels the same height.
    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            presets.forEach { preset ->
                FilterChip(
                    selected = selected == preset,
                    onClick = { onSelect(preset) },
                    label = { Text(label(preset), style = TabularStyle) },
                    shape = CircleShape,
                )
            }
        }
    }
}

@Composable
private fun CardLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(8.dp))
}

/**
 * "When the timer ends": one icon per enabled step (fade, pause, lock). Tapping it opens the settings,
 * where these steps are switched on and off. Without onClick it is only shown.
 */
@Composable
private fun EndActions(model: SettingsModel, compact: Boolean, onClick: (() -> Unit)?) {
    val actions = listOfNotNull(
        if (model.fadeEnabled) BonaNoxIcons.VolumeDown to stringResource(R.string.end_fade, model.fadeSeconds) else null,
        BonaNoxIcons.Pause to stringResource(R.string.end_pause),
        if (model.lockEnabled) Icons.Filled.Lock to stringResource(R.string.end_lock) else null,
    )
    // clickable() merges the children for TalkBack, so it reads label and all steps as one button.
    Column(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier.semantics(mergeDescendants = true) {})
    ) {
        // Landscape on a phone has about 300 dp of height; the icon labels explain themselves.
        if (!compact) CardLabel(stringResource(R.string.section_end))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            actions.forEach { (icon, label) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
