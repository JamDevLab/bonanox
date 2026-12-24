package de.jamdevlab.bonanox.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import de.jamdevlab.bonanox.AppSettings
import de.jamdevlab.bonanox.LockMethod
import de.jamdevlab.bonanox.R
import de.jamdevlab.bonanox.core.Fade
import de.jamdevlab.bonanox.core.Phase
import de.jamdevlab.bonanox.core.TimeCalc
import de.jamdevlab.bonanox.core.TimerButtons
import de.jamdevlab.bonanox.core.TimerLogic
import de.jamdevlab.bonanox.core.TimerState
import de.jamdevlab.bonanox.formatClock
import de.jamdevlab.bonanox.lock.ScreenLocker
import de.jamdevlab.bonanox.lock.ScreenOverlay
import de.jamdevlab.bonanox.ui.MainActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Foreground service that owns a running timer.
 *
 * Why a foreground service: Android freezes or kills background apps quickly. A foreground service
 * (with its mandatory notification) keeps the process alive. Because the CPU may still sleep while the
 * screen is off, the actual wake-ups come from AlarmManager alarms; an in-process coroutine is only a backup.
 *
 * All commands arrive as Intents with an action (start, adjust, cancel, wake). That makes notification
 * buttons, widget buttons, the quick settings tile and the alarm all simple PendingIntents.
 */
class TimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var settings: AppSettings
    private lateinit var media: MediaController
    private lateinit var watcher: AwakeWatcher
    private lateinit var overlay: ScreenOverlay

    private var backupJob: Job? = null
    private var fadeJob: Job? = null
    private var finishJob: Job? = null
    private var minuteJob: Job? = null
    private var originalVolume = -1
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        settings = AppSettings(this)
        media = MediaController(this)
        overlay = ScreenOverlay(this)
        watcher = AwakeWatcher(this) {
            // Shake or screen turned on near the end: the user is still awake.
            buzz()
            adjust(settings.quickExtendMin * MINUTE)
        }
        TimerStore.load(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                goForeground()
                // A new timer while the old one is still finishing (pausing / waiting for the screen
                // to go dark): stop that first, otherwise its final stopTimer() would end the new timer.
                abortFinish()
                dropStaleVolume()
                resetFade()
                val ms = intent.getLongExtra(EXTRA_MS, 0).coerceIn(TimerLogic.MIN_DURATION_MS, MAX_DURATION_MS)
                TimerStore.set(this, TimerLogic.start(System.currentTimeMillis(), ms))
                onStateChanged()
            }
            ACTION_ADJUST -> {
                // Can arrive via startForegroundService (tile, widget), so always promote first.
                goForeground()
                dropStaleVolume()
                adjust(intent.getLongExtra(EXTRA_MS, 0))
                stopIfIdle()
            }
            ACTION_CANCEL -> {
                goForeground()
                abortFinish()
                stopTimer()
            }
            ACTION_REPOST -> {
                // The user swiped the notification away; promoting again posts it anew.
                goForeground()
                if (finishJob == null) stopIfIdle()
            }
            else -> {
                // ACTION_WAKE from the alarm, or a resume from the UI after the process was restarted.
                TimerStore.loadForAlarm(this)
                goForeground()
                if (TimerStore.state.value is TimerState.Running) onStateChanged() else stopTimer()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        watcher.stop()
        scope.cancel()
        overlay.hide()
        ScreenLocker.restoreTimeout(this)
        releaseWakeLock()
        super.onDestroy()
    }

    private fun adjust(deltaMs: Long) {
        val state = TimerStore.state.value
        if (state !is TimerState.Running || deltaMs == 0L) return
        if (finishJob != null) {
            // Still awake while the screen is about to turn off: more time stops the ending, less changes nothing.
            if (deltaMs < 0) return
            abortFinish()
        }
        resetFade()
        TimerStore.set(this, TimerLogic.adjust(state, System.currentTimeMillis(), deltaMs))
        onStateChanged()
    }

    /** Re-evaluates what to do after any change: count, watch, fade or finish. */
    private fun onStateChanged() {
        if (finishJob != null) return
        val state = TimerStore.state.value as? TimerState.Running ?: return stopTimer()
        val now = System.currentTimeMillis()
        val fadeMs = settings.fadeMs
        val windowMs = settings.attentiveMs
        goForeground()
        updateWatcher(state, now, fadeMs, windowMs)
        when (TimerLogic.phase(state, now, fadeMs)) {
            Phase.IDLE -> stopTimer()
            Phase.COUNTING, Phase.FADING -> {
                val wakeAt = TimerLogic.nextWakeAt(state, now, fadeMs, windowMs)
                scheduleAlarm(this, wakeAt)
                backupJob?.cancel()
                backupJob = scope.launch {
                    delay(wakeAt - System.currentTimeMillis())
                    onStateChanged()
                }
                if (TimerLogic.phase(state, now, fadeMs) == Phase.FADING) startFade(state)
                else if (fadeJob != null) resetFade() // the fade was switched off or shortened meanwhile
                startMinuteTicker(state)
            }
            Phase.DUE -> finish()
        }
    }

    private fun updateWatcher(state: TimerState.Running, now: Long, fadeMs: Long, windowMs: Long) {
        val attentive = windowMs > 0 && TimerLogic.isAttentive(state, now, fadeMs, windowMs)
        if (attentive) {
            // Keep the CPU awake so sensor events and the countdown keep running with the screen off.
            // Renewed on every change, because an extension moves the end further away.
            acquireWakeLock(state.remainingMs(now) + 30_000)
            watcher.start(shake = settings.shakeEnabled, screen = settings.awakeEnabled)
        } else if (watcher.isActive) {
            watcher.stop()
        }
    }

    /** Refreshes the "min left" text whenever the minute changes; the chronometer counts by itself. */
    private fun startMinuteTicker(state: TimerState.Running) {
        minuteJob?.cancel()
        if (!settings.notificationMinutes) return
        // shortcut: coroutine delays can run late in Doze, so the text may lag; the chronometer stays exact.
        minuteJob = scope.launch {
            while (true) {
                val left = state.endAt - System.currentTimeMillis()
                if (left <= 0) break
                delay(TimeCalc.msToNextMinute(left))
                updateNotification()
            }
        }
    }

    private fun startFade(state: TimerState.Running) {
        if (fadeJob?.isActive == true) return
        if (wakeLock?.isHeld != true) acquireWakeLock(state.remainingMs(System.currentTimeMillis()) + 30_000)
        // After a process restart mid-fade the current volume is already lowered, so prefer the
        // original value saved when the fade began.
        originalVolume = savedVolume.takeIf { it >= 0 } ?: media.musicVolume
        savedVolume = originalVolume
        TimerStore.fading.value = true
        updateNotification()
        val fadeMs = settings.fadeMs
        fadeJob = scope.launch {
            while (isActive) {
                val remaining = state.remainingMs(System.currentTimeMillis())
                if (remaining <= 0) break
                val target = Fade.volumeIndex(originalVolume, Fade.factor(remaining, fadeMs))
                // Only ever lower the volume; never fight the user upwards.
                if (media.musicVolume > target) media.setMusicVolume(target)
                if (settings.dimScreen) overlay.show(Fade.dimAlpha(Fade.factor(remaining, fadeMs)))
                delay(250)
            }
            finish()
        }
    }

    /** Pause playback, restore volume, lock the screen, stop. */
    private fun finish() {
        if (finishJob != null) return
        watcher.stop()
        acquireWakeLock(15_000)
        backupJob?.cancel()
        finishJob = scope.launch {
            // Each step on its own: a failing step (e.g. device admin revoked in the meantime) must
            // neither crash the app at night nor skip the remaining steps.
            try {
                // Full dim at the end, also when the fade is switched off.
                if (settings.dimScreen) safely { overlay.show(Fade.MAX_DIM) }
                safely { media.pausePlayback() }
                // Restore the volume for next time, but only if playback really stopped,
                // otherwise the sleeping user would get the music back at full volume.
                safely {
                    val volume = originalVolume.takeIf { it >= 0 } ?: savedVolume
                    if (settings.restoreVolume && volume >= 0 && !media.isPlaying) media.setMusicVolume(volume)
                }
                originalVolume = -1
                savedVolume = -1
                if (settings.lockEnabled) safely { lockScreen() }
            } finally {
                // Also runs when this job is cancelled (new timer or stop during the lock wait).
                ScreenLocker.restoreTimeout(this@TimerService)
            }
            stopTimer()
        }
    }

    private suspend fun lockScreen() {
        when (settings.lockMethod) {
            LockMethod.DEVICE_ADMIN -> ScreenLocker.lockNowWithAdmin(this)
            LockMethod.SCREEN_TIMEOUT -> {
                // Screen already dark (the usual case at night): nothing to do.
                if (!ScreenLocker.isScreenOn(this)) return
                if (!ScreenLocker.shortenTimeout(this)) return
                acquireWakeLock(ADMIN_FALLBACK_MS + 10_000)
                // Wait until the screen has gone dark, then put the user's timeout back.
                val off = waitForScreenOff(ADMIN_FALLBACK_MS)
                // Some apps keep the screen on (video players, short-video feeds), so the timeout has no effect.
                // If device admin is enabled anyway, use it as a fallback.
                if (!off) ScreenLocker.lockNowWithAdmin(this)
                // Otherwise someone is probably still using the phone: give the timeout back right away,
                // so other apps don't go dark after a few seconds (stopTimer() then removes the dim layer).
                ScreenLocker.restoreTimeout(this)
            }
        }
    }

    /** Returns true once the screen is off, false if it is still on after [timeoutMs]. */
    private suspend fun waitForScreenOff(timeoutMs: Long): Boolean =
        withTimeoutOrNull(timeoutMs) {
            while (ScreenLocker.isScreenOn(this@TimerService)) delay(500)
            true
        } ?: false

    /** Stops a running finish sequence and puts the screen timeout back. */
    private fun abortFinish() {
        finishJob?.cancel()
        finishJob = null
        ScreenLocker.restoreTimeout(this)
    }

    /** Runs one step of the finish sequence; logs instead of crashing, but lets cancellation through. */
    private suspend fun safely(step: suspend () -> Unit) {
        try {
            step()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Finish step failed", e)
        }
    }

    /** Undo an ongoing fade (used when the timer is adjusted or cancelled). */
    private fun resetFade() {
        fadeJob?.cancel()
        fadeJob = null
        overlay.hide()
        // After a process kill only the persisted value is left.
        val volume = originalVolume.takeIf { it >= 0 } ?: savedVolume
        if (volume >= 0) media.setMusicVolume(volume)
        originalVolume = -1
        savedVolume = -1
        TimerStore.fading.value = false
    }

    /** Volume before the fade, persisted so it survives a process restart mid-fade (-1 = none). */
    private var savedVolume: Int
        get() = getSharedPreferences("timer", MODE_PRIVATE).getInt(KEY_SAVED_VOLUME, -1)
        set(value) = getSharedPreferences("timer", MODE_PRIVATE).edit { putInt(KEY_SAVED_VOLUME, value) }

    /** Without a timer the saved volume is left over from an old one; the user has chosen another since. */
    private fun dropStaleVolume() {
        if (TimerStore.state.value == TimerState.Idle) savedVolume = -1
    }

    private fun stopTimer() {
        if (finishJob?.isActive != true) resetFade() else TimerStore.fading.value = false
        overlay.hide()
        finishJob = null
        watcher.stop()
        backupJob?.cancel()
        minuteJob?.cancel()
        cancelAlarm(this)
        TimerStore.set(this, TimerState.Idle)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        releaseWakeLock()
        stopSelf()
    }

    private fun stopIfIdle() {
        if (TimerStore.state.value == TimerState.Idle) stopTimer()
    }

    private fun goForeground() {
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(), type)
    }

    private fun updateNotification() {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val state = TimerStore.state.value
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_moon)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(
                PendingIntent.getActivity(
                    this, 0, Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
        if (settings.keepNotification) {
            builder.setDeleteIntent(
                PendingIntent.getForegroundService(
                    this, REQ_REPOST, intent(this, ACTION_REPOST),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
        }
        if (state is TimerState.Running) {
            val title = if (TimerStore.fading.value) R.string.notif_fading else R.string.notif_running
            builder.setContentTitle(getString(title))
                .setContentText(
                    if (settings.notificationMinutes) {
                        TimeCalc.minutesLeft(state.endAt - System.currentTimeMillis())
                            .let { resources.getQuantityString(R.plurals.minutes_left, it, it) }
                    } else {
                        getString(R.string.ends_at, formatClock(state.endAt))
                    }
                )
                // The system renders the countdown itself, so we don't have to update every second.
                .setWhen(state.endAt)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
            settings.timerButtons.forEachIndexed { i, minutes ->
                builder.addAction(0, buttonLabel(this, minutes), buttonIntent(this, minutes, REQ_NOTIFICATION + i))
            }
        } else {
            builder.setContentTitle(getString(R.string.app_name))
        }
        return builder.build()
    }

    private fun acquireWakeLock(timeoutMs: Long) {
        releaseWakeLock()
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bonanox:timer")
            .apply { acquire(timeoutMs) }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    companion object {
        const val CHANNEL_ID = "timer"
        private const val NOTIFICATION_ID = 1
        const val MINUTE = 60_000L
        private const val ADMIN_FALLBACK_MS = 45_000L
        /** Device minimum screen timeouts are 10-15 s; after this the screen is clearly being kept on. */
        private const val MAX_DURATION_MS = 24 * 60 * MINUTE
        private const val KEY_SAVED_VOLUME = "saved_volume"
        private const val TAG = "BonaNox"

        /** Request-code ranges, so PendingIntents from different places don't overwrite each other. */
        const val REQ_NOTIFICATION = 100
        const val REQ_WIDGET_BUTTON = 200
        const val REQ_WIDGET_PRESET = 300
        private const val REQ_REPOST = 400

        private const val ACTION_START = "de.jamdevlab.bonanox.START"
        private const val ACTION_ADJUST = "de.jamdevlab.bonanox.ADJUST"
        private const val ACTION_CANCEL = "de.jamdevlab.bonanox.CANCEL"
        private const val ACTION_WAKE = "de.jamdevlab.bonanox.WAKE"
        private const val ACTION_REPOST = "de.jamdevlab.bonanox.REPOST"
        private const val EXTRA_MS = "ms"

        private fun intent(context: Context, action: String, ms: Long = 0) =
            Intent(context, TimerService::class.java).setAction(action).putExtra(EXTRA_MS, ms)

        fun start(context: Context, durationMs: Long) =
            ContextCompat.startForegroundService(context, intent(context, ACTION_START, durationMs))

        // startForegroundService also works when the caller is in the background (e.g. the tile);
        // the service promotes itself to foreground first for every command.
        fun adjust(context: Context, deltaMs: Long) {
            ContextCompat.startForegroundService(context, intent(context, ACTION_ADJUST, deltaMs))
        }

        fun cancel(context: Context) {
            ContextCompat.startForegroundService(context, intent(context, ACTION_CANCEL))
        }

        /** Re-attach to a timer that survived a process restart. */
        fun resume(context: Context) = ContextCompat.startForegroundService(context, intent(context, ACTION_WAKE))

        /** The running timer has new settings (fade, watcher, notification). */
        fun settingsChanged(context: Context) {
            if (TimerStore.state.value is TimerState.Running) resume(context)
        }

        /** After a reboot or an app update: go on with the timer, or undo a fade that was cut off. */
        fun afterRestart(context: Context) {
            TimerStore.load(context)
            if (TimerStore.state.value is TimerState.Running) {
                resume(context)
                return
            }
            val prefs = context.getSharedPreferences("timer", MODE_PRIVATE)
            val volume = prefs.getInt(KEY_SAVED_VOLUME, -1)
            if (volume >= 0) MediaController(context).setMusicVolume(volume)
            prefs.edit { remove(KEY_SAVED_VOLUME) }
        }

        /** PendingIntent that starts a timer, e.g. for widget preset buttons. */
        fun startPendingIntent(context: Context, minutes: Int, requestCode: Int): PendingIntent =
            PendingIntent.getForegroundService(
                context, requestCode, intent(context, ACTION_START, minutes * MINUTE),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

        /** PendingIntent for a configured timer button: minutes to add/remove, or [TimerButtons.STOP]. */
        fun buttonIntent(context: Context, minutes: Int, requestCode: Int): PendingIntent {
            val i = if (minutes == TimerButtons.STOP) intent(context, ACTION_CANCEL) else intent(context, ACTION_ADJUST, minutes * MINUTE)
            return PendingIntent.getForegroundService(
                context, requestCode, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        /** "+10 min", "−10 min" or "Stop". */
        fun buttonLabel(context: Context, minutes: Int): String = when {
            minutes == TimerButtons.STOP -> context.getString(R.string.stop)
            minutes > 0 -> context.getString(R.string.plus_minutes, minutes)
            else -> context.getString(R.string.minus_minutes, -minutes)
        }

        fun createChannel(context: Context) {
            val channel = NotificationChannel(
                CHANNEL_ID, context.getString(R.string.channel_timer), NotificationManager.IMPORTANCE_LOW
            ).apply { setShowBadge(false) }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        fun canScheduleExactAlarms(context: Context): Boolean =
            Build.VERSION.SDK_INT < 31 || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

        private fun alarmIntent(context: Context): PendingIntent = PendingIntent.getForegroundService(
            context, 0, intent(context, ACTION_WAKE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        /**
         * Exact alarms fire on time even in Doze. Without the "Alarms & reminders" permission we fall back
         * to an inexact alarm, which Android may delay by several minutes.
         */
        private fun scheduleAlarm(context: Context, at: Long) {
            val am = context.getSystemService(AlarmManager::class.java)
            if (canScheduleExactAlarms(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarmIntent(context))
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarmIntent(context))
            }
        }

        private fun cancelAlarm(context: Context) {
            context.getSystemService(AlarmManager::class.java).cancel(alarmIntent(context))
        }
    }
}
