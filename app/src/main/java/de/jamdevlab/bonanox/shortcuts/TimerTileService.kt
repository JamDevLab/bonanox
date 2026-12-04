package de.jamdevlab.bonanox.shortcuts

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import de.jamdevlab.bonanox.AppSettings
import de.jamdevlab.bonanox.R
import de.jamdevlab.bonanox.core.TimeCalc
import de.jamdevlab.bonanox.core.TimerState
import de.jamdevlab.bonanox.service.TimerService
import de.jamdevlab.bonanox.service.TimerStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Quick settings tile. Idle: tap starts the timer with the last used duration.
 * Running: shows the remaining time, tap extends by the quick extension.
 * Long-press opens the app (handled by the system via the QS_TILE_PREFERENCES intent filter).
 */
class TimerTileService : TileService() {

    private var ticker: Job? = null

    override fun onStartListening() {
        super.onStartListening()
        TimerStore.load(this)
        render()
        // While the panel is open, refresh the remaining time once per second.
        ticker = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                delay(1_000)
                render()
            }
        }
    }

    override fun onStopListening() {
        ticker?.cancel()
        ticker = null
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        val settings = AppSettings(this)
        if (TimerStore.state.value is TimerState.Running) {
            TimerService.adjust(this, settings.quickExtendMin * TimerService.MINUTE)
        } else {
            val minutes = settings.lastDurationMin
            try {
                TimerService.start(this, minutes * TimerService.MINUTE)
            } catch (_: IllegalStateException) {
                // Some Android versions don't let a tile start a foreground service directly:
                // go through the invisible trampoline activity instead.
                val intent = ActionActivity.startIntent(this, minutes)
                if (Build.VERSION.SDK_INT >= 34) {
                    startActivityAndCollapse(
                        PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                    )
                } else {
                    startLegacy(intent)
                }
            }
        }
        render()
    }

    // Only used below Android 14, where the PendingIntent variant does not exist yet.
    @SuppressLint("StartActivityAndCollapseDeprecated")
    @Suppress("DEPRECATION")
    private fun startLegacy(intent: android.content.Intent) = startActivityAndCollapse(intent)

    private fun render() {
        val tile = qsTile ?: return
        val state = TimerStore.state.value
        tile.icon = Icon.createWithResource(this, R.drawable.ic_stat_moon)
        tile.label = getString(R.string.tile_label)
        if (state is TimerState.Running) {
            tile.state = Tile.STATE_ACTIVE
            if (Build.VERSION.SDK_INT >= 29) tile.subtitle = TimeCalc.formatRemaining(state.remainingMs(System.currentTimeMillis()))
        } else {
            tile.state = Tile.STATE_INACTIVE
            if (Build.VERSION.SDK_INT >= 29) tile.subtitle = getString(R.string.minutes_only, AppSettings(this).lastDurationMin)
        }
        tile.updateTile()
    }

    companion object {
        fun requestUpdate(context: Context) {
            requestListeningState(context, ComponentName(context, TimerTileService::class.java))
        }
    }
}
