package de.jamdevlab.bonanox.shortcuts

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import de.jamdevlab.bonanox.service.TimerService

/**
 * Invisible "trampoline" activity for app shortcuts and the quick settings tile fallback.
 *
 * Why an activity: starting a foreground service from the background is restricted since Android 12,
 * but an activity the user just launched counts as foreground. It starts the service and closes at once
 * (translucent theme, no history), so the user never sees it.
 */
class ActionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (intent?.action) {
            ACTION_START -> {
                val minutes = intent.getIntExtra(EXTRA_MINUTES, 0)
                if (minutes in 1..24 * 60) TimerService.start(this, minutes * TimerService.MINUTE)
            }
            ACTION_STOP -> TimerService.cancel(this)
        }
        finish()
    }

    companion object {
        const val ACTION_START = "de.jamdevlab.bonanox.action.START_TIMER"
        const val ACTION_STOP = "de.jamdevlab.bonanox.action.STOP_TIMER"
        const val EXTRA_MINUTES = "minutes"

        fun startIntent(context: Context, minutes: Int) =
            Intent(context, ActionActivity::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_MINUTES, minutes)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
    }
}
