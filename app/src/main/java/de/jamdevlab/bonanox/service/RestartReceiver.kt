package de.jamdevlab.bonanox.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** A reboot deletes the alarms and an app update ends the service: pick up a timer that still runs. */
class RestartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            TimerService.afterRestart(context)
        }
    }
}
