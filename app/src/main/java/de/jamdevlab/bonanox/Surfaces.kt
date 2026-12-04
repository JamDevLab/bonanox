package de.jamdevlab.bonanox

import android.content.Context
import de.jamdevlab.bonanox.shortcuts.Shortcuts
import de.jamdevlab.bonanox.shortcuts.TimerTileService
import de.jamdevlab.bonanox.widget.BaseTimerWidget

/** Everything outside the app that shows timer state or settings: widget, tile, launcher shortcuts. */
object Surfaces {
    fun refresh(context: Context) {
        val app = context.applicationContext
        runCatching { BaseTimerWidget.updateAll(app) }
        runCatching { TimerTileService.requestUpdate(app) }
        runCatching { Shortcuts.update(app) }
    }
}
