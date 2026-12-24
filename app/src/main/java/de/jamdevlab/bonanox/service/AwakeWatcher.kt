package de.jamdevlab.bonanox.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import de.jamdevlab.bonanox.core.ShakeDetector

/**
 * Watches for signs that the user is still awake during the last minutes of the timer:
 * a shake of the phone, or the screen being turned on.
 *
 * Only active inside that short window, so the accelerometer doesn't drain the battery all night.
 */
class AwakeWatcher(private val context: Context, private val onAwake: () -> Unit) {

    private val sensors = context.getSystemService(SensorManager::class.java)
    private var detector = ShakeDetector()
    private var shakeOn = false
    private var screenOn = false

    private val shakeListener = object : SensorEventListener {
        override fun onSensorChanged(e: SensorEvent) {
            // event.timestamp is in nanoseconds
            if (detector.onSample(e.timestamp / 1_000_000, e.values[0], e.values[1], e.values[2])) onAwake()
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_ON) onAwake()
        }
    }

    val isActive: Boolean get() = shakeOn || screenOn

    /** Can be called again with other settings while it runs. */
    fun start(shake: Boolean, screen: Boolean) {
        if ((shakeOn && !shake) || (screenOn && !screen)) stop()
        if (shake && !shakeOn) {
            val accel = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (accel != null) {
                detector = ShakeDetector()
                shakeOn = sensors.registerListener(shakeListener, accel, SensorManager.SENSOR_DELAY_GAME)
            }
        }
        if (screen && !screenOn) {
            ContextCompat.registerReceiver(
                context, screenReceiver, IntentFilter(Intent.ACTION_SCREEN_ON), ContextCompat.RECEIVER_NOT_EXPORTED
            )
            screenOn = true
        }
    }

    fun stop() {
        if (shakeOn) sensors.unregisterListener(shakeListener)
        if (screenOn) context.unregisterReceiver(screenReceiver)
        shakeOn = false
        screenOn = false
    }
}

/** Short double buzz as feedback that the timer was extended without looking at the screen. */
fun Context.buzz() {
    val vibrator = if (Build.VERSION.SDK_INT >= 31) {
        getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Vibrator::class.java)
    }
    vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 60, 90, 60), -1))
}
