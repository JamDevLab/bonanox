package de.jamdevlab.bonanox.service

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.jamdevlab.bonanox.core.TimerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class TimerServiceTest {

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val audio = app.getSystemService(AudioManager::class.java)
    private val prefs = app.getSharedPreferences("timer", Context.MODE_PRIVATE)
    private lateinit var service: ServiceController<TimerService>

    @Before
    fun setUp() {
        TimerStore.load(app)
        TimerStore.set(app, TimerState.Idle)
        service = Robolectric.buildService(TimerService::class.java).create()
    }

    /** Hands the last startForegroundService() call to the service, as Android would. */
    private fun deliver() {
        service.get().onStartCommand(shadowOf(app).nextStartedService, 0, 1)
    }

    private var volume: Int
        get() = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        set(v) = audio.setStreamVolume(AudioManager.STREAM_MUSIC, v, 0)

    @Test
    fun aNewTimerIgnoresTheVolumeOfAnOldOne() {
        prefs.edit { putInt("saved_volume", 9) }
        volume = 3
        TimerService.start(app, 10 * TimerService.MINUTE)
        deliver()
        assertEquals(3, volume)
    }

    @Test
    fun restartUndoesACutOffFade() {
        prefs.edit { putInt("saved_volume", 9) }
        volume = 1
        RestartReceiver().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))
        assertEquals(9, volume)
        assertEquals(-1, prefs.getInt("saved_volume", -1))
        assertNull(shadowOf(app).nextStartedService)
    }

    @Test
    fun restartGoesOnWithARunningTimer() {
        val now = System.currentTimeMillis()
        TimerStore.set(app, TimerState.Running(now, now + 5 * TimerService.MINUTE))
        RestartReceiver().onReceive(app, Intent(Intent.ACTION_BOOT_COMPLETED))
        assertEquals(TimerService::class.java.name, shadowOf(app).nextStartedService.component?.className)
    }

    @Test
    fun moreTimeWhileFinishingKeepsTheTimer() {
        val now = System.currentTimeMillis()
        val ended = TimerState.Running(now - 10 * TimerService.MINUTE, now - 100)
        TimerStore.set(app, ended)
        TimerService.resume(app)
        deliver() // starts finishing: the pause key and then a wait
        TimerService.adjust(app, -5 * TimerService.MINUTE)
        deliver()
        assertEquals(ended, TimerStore.state.value)
        TimerService.adjust(app, 5 * TimerService.MINUTE)
        deliver()
        ShadowLooper.idleMainLooper(5, TimeUnit.SECONDS)
        val state = TimerStore.state.value
        assertTrue("$state", state is TimerState.Running && state.endAt >= now + 5 * TimerService.MINUTE)
    }
}
