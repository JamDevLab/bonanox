package de.jamdevlab.bonanox.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import de.jamdevlab.bonanox.AppSettings
import de.jamdevlab.bonanox.R
import de.jamdevlab.bonanox.core.TimeCalc
import de.jamdevlab.bonanox.core.TimerState
import de.jamdevlab.bonanox.service.TimerService
import de.jamdevlab.bonanox.service.TimerStore
import de.jamdevlab.bonanox.ui.MainActivity
import java.time.ZoneId

/** Classic RemoteViews home screen widget: preset buttons when idle, countdown and controls when running. */
class TimerWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        render(context, manager, appWidgetIds)
    }

    companion object {
        private val PRESET_IDS = intArrayOf(
            R.id.widget_preset_1, R.id.widget_preset_2, R.id.widget_preset_3,
            R.id.widget_preset_4, R.id.widget_preset_5, R.id.widget_preset_6
        )
        private val BUTTON_IDS = intArrayOf(R.id.widget_button_1, R.id.widget_button_2, R.id.widget_button_3)

        /** Re-render every placed widget instance (call when the timer state or settings change). */
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, TimerWidget::class.java))
            if (ids.isNotEmpty()) render(context, manager, ids)
        }

        private fun render(context: Context, manager: AppWidgetManager, ids: IntArray) {
            TimerStore.load(context)
            val state = TimerStore.state.value
            val settings = AppSettings(context)
            val views = RemoteViews(context.packageName, R.layout.widget_timer)

            // Tapping the header opens the app.
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            views.setOnClickPendingIntent(R.id.widget_header, open)

            if (state is TimerState.Running) {
                views.setViewVisibility(R.id.widget_idle_group, View.GONE)
                views.setViewVisibility(R.id.widget_running_group, View.VISIBLE)

                // Chronometer counts down on its own, no periodic updates needed.
                val remaining = state.remainingMs(System.currentTimeMillis())
                views.setChronometer(R.id.widget_countdown, SystemClock.elapsedRealtime() + remaining, null, true)
                views.setChronometerCountDown(R.id.widget_countdown, true)
                views.setTextViewText(
                    R.id.widget_ends_at,
                    context.getString(R.string.ends_at, TimeCalc.formatClock(state.endAt, ZoneId.systemDefault()))
                )

                val buttons = settings.timerButtons
                BUTTON_IDS.forEachIndexed { i, id ->
                    if (i < buttons.size) {
                        views.setViewVisibility(id, View.VISIBLE)
                        views.setTextViewText(id, TimerService.buttonLabel(context, buttons[i]))
                        views.setOnClickPendingIntent(
                            id, TimerService.buttonIntent(context, buttons[i], TimerService.REQ_WIDGET_BUTTON + i)
                        )
                    } else {
                        views.setViewVisibility(id, View.GONE)
                    }
                }
            } else {
                views.setViewVisibility(R.id.widget_running_group, View.GONE)
                views.setViewVisibility(R.id.widget_idle_group, View.VISIBLE)

                val presets = settings.presets
                PRESET_IDS.forEachIndexed { i, id ->
                    if (i < presets.size) {
                        views.setViewVisibility(id, View.VISIBLE)
                        views.setTextViewText(id, context.getString(R.string.minutes_only, presets[i]))
                        views.setOnClickPendingIntent(
                            id, TimerService.startPendingIntent(context, presets[i], TimerService.REQ_WIDGET_PRESET + i)
                        )
                    } else {
                        views.setViewVisibility(id, View.GONE)
                    }
                }
            }
            manager.updateAppWidget(ids, views)
        }
    }
}
