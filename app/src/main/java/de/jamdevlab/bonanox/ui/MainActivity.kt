package de.jamdevlab.bonanox.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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
import de.jamdevlab.bonanox.lock.ScreenLocker
import de.jamdevlab.bonanox.service.TimerService
import de.jamdevlab.bonanox.service.TimerStore
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.ZoneId
import java.time.Instant
import kotlin.math.ceil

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

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        resumeCount++
        if (!granted) {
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
                onBack = { showSettings = false },
            )
            return@Box
        }
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            // A transparent container has no matching content color, so text would fall back to black.
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium) },
                    actions = {
                        IconButton(onClick = { showSettings = true }) {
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
            val panelMinHeight = (maxHeight - cardsHeight - (if (issues.isEmpty()) 8.dp else 24.dp) - 24.dp).coerceAtLeast(0.dp)
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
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
                                        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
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
                Spacer(Modifier.height(if (issues.isEmpty()) 8.dp else 24.dp))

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
                        RunningPanel(shown, fading, now, model.timerButtons, Modifier.heightIn(min = panelMinHeight))
                    } else {
                        SetupPanel(model, now, Modifier.heightIn(min = panelMinHeight)) { ms ->
                            if (Build.VERSION.SDK_INT >= 33 && SetupIssue.NOTIFICATIONS in issues) {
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SetupPanel(model: SettingsModel, now: Long, modifier: Modifier = Modifier, onStart: (Long) -> Unit) {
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

    Column(modifier.widthIn(max = 480.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            Mode.entries.forEachIndexed { i, m ->
                SegmentedButton(
                    selected = mode == m,
                    onClick = { mode = m; model.clockMode = m == Mode.CLOCK },
                    shape = SegmentedButtonDefaults.itemShape(i, Mode.entries.size),
                ) { Text(stringResource(if (m == Mode.DURATION) R.string.mode_duration else R.string.mode_clock)) }
            }
        }
        Spacer(Modifier.height(24.dp))
        // Free space: one part above the dial, two below. RunningPanel uses the same split and the
        // same fixed height below the ring, so the ring appears exactly where the dial was.
        Spacer(Modifier.weight(1f))

        val dialModifier = Modifier.fillMaxWidth(0.88f)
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
                        stringResource(R.string.until_clock, TimeCalc.formatClock(now + minutes * 60_000L, zone)),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth(),
            ) {
                model.presets.forEach { preset ->
                    FilterChip(
                        selected = minutes == preset,
                        onClick = { minutes = preset },
                        label = { Text("$preset", style = TabularStyle) },
                        shape = CircleShape,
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
                    Text(formatMinuteOfDay(clockMinuteOfDay), style = MaterialTheme.typography.displayMedium)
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
            Spacer(Modifier.height(16.dp))
            // One line that scrolls sideways instead of wrapping, so the start button stays in place.
            // The Box centers the row while it fits; once wider than the screen it scrolls.
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
              ) {
                model.clockPresets.forEach { preset ->
                    FilterChip(
                        selected = clockMinuteOfDay == preset,
                        onClick = { clockMinuteOfDay = preset },
                        label = { Text(formatMinuteOfDay(preset), style = TabularStyle) },
                        shape = CircleShape,
                    )
                }
              }
            }
        }

        // Takes the free space, so hint and start button sit at the bottom, in thumb reach.
        Spacer(Modifier.weight(2f))
        Spacer(Modifier.height(28.dp)) // minimum gap when the screen is too short
        Text(
            listOfNotNull(
                if (model.fadeEnabled) stringResource(R.string.summary_fade, model.fadeSeconds) else null,
                stringResource(R.string.summary_pause),
                if (model.lockEnabled) stringResource(R.string.summary_lock) else null,
            // Non-breaking spaces inside each item: the line may only wrap after a separator dot.
            ).joinToString("\u00A0\u00A0·  ") { it.replace(' ', '\u00A0') },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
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
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = CircleShape,
            contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.start_timer), style = MaterialTheme.typography.titleMedium)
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
private fun RunningPanel(state: TimerState.Running, fading: Boolean, now: Long, buttons: List<Int>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val zone = ZoneId.systemDefault()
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

    Column(modifier.widthIn(max = 480.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        // Same top offset and space split as SetupPanel, so the ring stays in place on start.
        Spacer(Modifier.height(ModeSwitchHeight + 24.dp))
        Spacer(Modifier.weight(1f))
        ProgressRing(progress * ringT, Modifier.fillMaxWidth(0.88f)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = textT; scaleX = 0.9f + 0.1f * textT; scaleY = scaleX },
            ) {
                Text(TimeCalc.formatRemaining(state.remainingMs(now)), style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.ends_at, TimeCalc.formatClock(state.endAt, zone)),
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
        Spacer(Modifier.weight(2f))
        // Matches SetupPanel's fixed height below the dial (chips, gaps, hint, button) minus the buttons
        // here, so both panels split the free space the same way. Measured on the doc screenshots.
        Spacer(Modifier.height(44.dp))
        Column(Modifier.graphicsLayer { alpha = buttonsT; translationY = (1f - buttonsT) * 24.dp.toPx() }) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // The stop button always exists below, so only the time buttons are shown here.
                buttons.filter { it != TimerButtons.STOP }.forEach { m ->
                    FilledTonalButton(
                        onClick = { TimerService.adjust(context, m * TimerService.MINUTE) },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = CircleShape,
                    ) { Text(TimerService.buttonLabel(context, m), style = MaterialTheme.typography.titleMedium) }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { TimerService.cancel(context) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text(stringResource(R.string.stop), style = MaterialTheme.typography.titleMedium) }
        }
    }
}

private const val INTRO_MS = 1100
private const val INTRO_WINDOW_MS = 3_000L

/** Height of the Duration/Clock switch (Material 3 segmented buttons are 40 dp high). */
private val ModeSwitchHeight = 40.dp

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
