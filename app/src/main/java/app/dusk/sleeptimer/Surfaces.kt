package app.dusk.sleeptimer

import android.content.Context
import app.dusk.sleeptimer.shortcuts.Shortcuts
import app.dusk.sleeptimer.shortcuts.TimerTileService
import app.dusk.sleeptimer.widget.TimerWidget

/** Everything outside the app that shows timer state or settings: widget, tile, launcher shortcuts. */
object Surfaces {
    fun refresh(context: Context) {
        val app = context.applicationContext
        runCatching { TimerWidget.updateAll(app) }
        runCatching { TimerTileService.requestUpdate(app) }
        runCatching { Shortcuts.update(app) }
    }
}
