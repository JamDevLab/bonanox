package app.dusk.sleeptimer.service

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
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import app.dusk.sleeptimer.AppSettings
import app.dusk.sleeptimer.LockMethod
import app.dusk.sleeptimer.R
import app.dusk.sleeptimer.core.Fade
import app.dusk.sleeptimer.core.Phase
import app.dusk.sleeptimer.core.TimeCalc
import app.dusk.sleeptimer.core.TimerLogic
import app.dusk.sleeptimer.core.TimerState
import app.dusk.sleeptimer.lock.ScreenLocker
import app.dusk.sleeptimer.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.ZoneId

/**
 * Foreground service that owns a running timer.
 *
 * Why a foreground service: Android freezes or kills background apps quickly. A foreground service
 * (with its mandatory notification) keeps the process alive. Because the CPU may still sleep while the
 * screen is off, the actual wake-up comes from an AlarmManager alarm ([scheduleAlarm]); an in-process
 * coroutine is only a backup.
 *
 * All commands arrive as Intents with an action (start, extend, cancel, wake), which also makes the
 * notification buttons and the alarm simple PendingIntents.
 */
class TimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var settings: AppSettings
    private lateinit var media: MediaController

    private var backupJob: Job? = null
    private var fadeJob: Job? = null
    private var finishJob: Job? = null
    private var originalVolume = -1
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        settings = AppSettings(this)
        media = MediaController(this)
        TimerStore.load(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val now = System.currentTimeMillis()
        when (intent?.action) {
            ACTION_START -> {
                val ms = intent.getLongExtra(EXTRA_MS, 0)
                resetFade()
                TimerStore.set(this, TimerLogic.start(now, ms))
                onStateChanged()
            }
            ACTION_EXTEND -> {
                val state = TimerStore.state.value
                if (state is TimerState.Running && finishJob == null) {
                    resetFade()
                    TimerStore.set(this, TimerLogic.extend(state, now, intent.getLongExtra(EXTRA_MS, 0)))
                    onStateChanged()
                } else {
                    stopIfIdle()
                }
            }
            ACTION_CANCEL -> stopTimer()
            else -> {
                // ACTION_WAKE from the alarm, or a resume from the UI after the process was restarted.
                goForeground()
                if (TimerStore.state.value is TimerState.Running) onStateChanged() else stopTimer()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        ScreenLocker.restoreTimeout(this)
        releaseWakeLock()
        super.onDestroy()
    }

    /** Re-evaluates what to do after any change: count, fade or finish. */
    private fun onStateChanged() {
        val state = TimerStore.state.value as? TimerState.Running ?: return stopTimer()
        goForeground()
        when (TimerLogic.phase(state, System.currentTimeMillis(), settings.fadeMs)) {
            Phase.IDLE -> stopTimer()
            Phase.COUNTING -> {
                val wakeAt = TimerLogic.nextWakeAt(state, settings.fadeMs)
                scheduleAlarm(this, wakeAt)
                backupJob?.cancel()
                backupJob = scope.launch {
                    delay(wakeAt - System.currentTimeMillis())
                    onStateChanged()
                }
            }
            Phase.FADING -> {
                scheduleAlarm(this, state.endAt)
                startFade(state)
            }
            Phase.DUE -> finish()
        }
    }

    private fun startFade(state: TimerState.Running) {
        if (fadeJob?.isActive == true) return
        acquireWakeLock(settings.fadeMs + 30_000)
        originalVolume = media.musicVolume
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
                delay(250)
            }
            finish()
        }
    }

    /** Pause playback, restore volume, lock the screen, stop. */
    private fun finish() {
        if (finishJob != null) return
        acquireWakeLock(15_000)
        backupJob?.cancel()
        finishJob = scope.launch {
            media.pausePlayback()
            // Restore the volume for next time, but only if playback really stopped,
            // otherwise the sleeping user would get the music back at full volume.
            if (originalVolume >= 0 && !media.isPlaying) media.setMusicVolume(originalVolume)
            originalVolume = -1
            if (settings.lockEnabled) lockScreen()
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
                acquireWakeLock(LOCK_WAIT_MS + 10_000)
                // Wait until the screen has gone dark, then put the user's timeout back.
                // If someone keeps using the phone, give up after LOCK_WAIT_MS.
                withTimeoutOrNull(LOCK_WAIT_MS) {
                    while (ScreenLocker.isScreenOn(this@TimerService)) delay(500)
                }
                ScreenLocker.restoreTimeout(this)
            }
        }
    }

    /** Undo an ongoing fade (used when the timer is extended or cancelled). */
    private fun resetFade() {
        fadeJob?.cancel()
        fadeJob = null
        if (originalVolume >= 0) media.setMusicVolume(originalVolume)
        originalVolume = -1
        TimerStore.fading.value = false
    }

    private fun stopTimer() {
        if (finishJob?.isActive != true) resetFade() else TimerStore.fading.value = false
        finishJob = null
        backupJob?.cancel()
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
        if (state is TimerState.Running) {
            val title = if (TimerStore.fading.value) R.string.notif_fading else R.string.notif_running
            builder.setContentTitle(getString(title))
                .setContentText(getString(R.string.ends_at, TimeCalc.formatClock(state.endAt, ZoneId.systemDefault())))
                // The system renders the countdown itself, so we don't have to update every second.
                .setWhen(state.endAt)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .addAction(0, getString(R.string.plus_minutes, 5), commandIntent(ACTION_EXTEND, 5 * MINUTE, 1))
                .addAction(0, getString(R.string.plus_minutes, 15), commandIntent(ACTION_EXTEND, 15 * MINUTE, 2))
                .addAction(0, getString(R.string.stop), commandIntent(ACTION_CANCEL, 0, 3))
        } else {
            builder.setContentTitle(getString(R.string.app_name))
        }
        return builder.build()
    }

    private fun commandIntent(action: String, ms: Long, requestCode: Int): PendingIntent =
        PendingIntent.getService(
            this, requestCode,
            Intent(this, TimerService::class.java).setAction(action).putExtra(EXTRA_MS, ms),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private fun acquireWakeLock(timeoutMs: Long) {
        releaseWakeLock()
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "dusk:timer")
            .apply { acquire(timeoutMs) }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    companion object {
        const val CHANNEL_ID = "timer"
        private const val NOTIFICATION_ID = 1
        private const val MINUTE = 60_000L
        private const val LOCK_WAIT_MS = 120_000L

        private const val ACTION_START = "app.dusk.sleeptimer.START"
        private const val ACTION_EXTEND = "app.dusk.sleeptimer.EXTEND"
        private const val ACTION_CANCEL = "app.dusk.sleeptimer.CANCEL"
        private const val ACTION_WAKE = "app.dusk.sleeptimer.WAKE"
        private const val EXTRA_MS = "ms"

        fun start(context: Context, durationMs: Long) = ContextCompat.startForegroundService(
            context, Intent(context, TimerService::class.java).setAction(ACTION_START).putExtra(EXTRA_MS, durationMs)
        )

        fun extend(context: Context, ms: Long) {
            context.startService(Intent(context, TimerService::class.java).setAction(ACTION_EXTEND).putExtra(EXTRA_MS, ms))
        }

        fun cancel(context: Context) {
            context.startService(Intent(context, TimerService::class.java).setAction(ACTION_CANCEL))
        }

        /** Re-attach to a timer that survived a process restart. */
        fun resume(context: Context) = ContextCompat.startForegroundService(
            context, Intent(context, TimerService::class.java).setAction(ACTION_WAKE)
        )

        fun createChannel(context: Context) {
            val channel = NotificationChannel(
                CHANNEL_ID, context.getString(R.string.channel_timer), NotificationManager.IMPORTANCE_LOW
            ).apply { setShowBadge(false) }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        fun canScheduleExactAlarms(context: Context): Boolean =
            Build.VERSION.SDK_INT < 31 || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

        private fun alarmIntent(context: Context): PendingIntent = PendingIntent.getForegroundService(
            context, 0, Intent(context, TimerService::class.java).setAction(ACTION_WAKE),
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
