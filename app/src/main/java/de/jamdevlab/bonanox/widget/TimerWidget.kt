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
import de.jamdevlab.bonanox.core.TimerButtons
import de.jamdevlab.bonanox.core.TimerState
import de.jamdevlab.bonanox.service.TimerService
import de.jamdevlab.bonanox.service.TimerStore
import de.jamdevlab.bonanox.ui.MainActivity
import java.time.ZoneId

/**
 * Base for all home screen widgets. Android tells widget types apart by their receiver class,
 * so each size is its own small subclass that only builds its [RemoteViews].
 * None of them need periodic updates: a Chronometer counts down by itself, and [updateAll] runs
 * whenever the timer state or the settings change.
 */
abstract class BaseTimerWidget : AppWidgetProvider() {

    abstract fun build(context: Context, state: TimerState, settings: AppSettings): RemoteViews

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        TimerStore.load(context)
        manager.updateAppWidget(appWidgetIds, build(context, TimerStore.state.value, AppSettings(context)))
    }

    companion object {
        private val all: List<BaseTimerWidget> get() = listOf(TimerWidget(), CompactTimerWidget(), SmallTimerWidget())

        /** Re-render every placed widget of every size. */
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            for (widget in all) {
                val ids = manager.getAppWidgetIds(ComponentName(context, widget.javaClass))
                if (ids.isNotEmpty()) widget.onUpdate(context, manager, ids)
            }
        }

        internal fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        /** Lets a Chronometer count down to the end of the timer on its own. */
        internal fun RemoteViews.countdown(id: Int, state: TimerState.Running) {
            val remaining = state.remainingMs(System.currentTimeMillis())
            setChronometer(id, SystemClock.elapsedRealtime() + remaining, null, true)
            setChronometerCountDown(id, true)
        }

        /** Gives a text button the outlined red look when it is a stop button. */
        internal fun RemoteViews.styleButton(context: Context, id: Int, minutes: Int) {
            val stop = minutes == TimerButtons.STOP
            setInt(id, "setBackgroundResource", if (stop) R.drawable.widget_stop_bg else R.drawable.widget_button_bg)
            setTextColor(id, context.getColor(if (stop) R.color.widget_error else R.color.widget_primary))
        }

        internal fun lastDuration(context: Context, settings: AppSettings) =
            context.getString(R.string.minutes_only, settings.lastDurationMin)

        // Request codes keep the PendingIntents of the different widgets apart.
        internal const val REQ_LARGE = 400
        internal const val REQ_COMPACT = 401
        internal const val REQ_SMALL = 402
        internal const val REQ_COMPACT_BTN = 410
        internal const val REQ_COMPACT_STP = 411
    }
}

/** Large widget (4x2): last duration, start button and presets; countdown and timer buttons while running. */
class TimerWidget : BaseTimerWidget() {

    override fun build(context: Context, state: TimerState, settings: AppSettings): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_timer)
        views.setOnClickPendingIntent(R.id.widget_header, openApp(context))

        val running = state is TimerState.Running
        views.setViewVisibility(R.id.widget_idle_group, if (running) View.GONE else View.VISIBLE)
        views.setViewVisibility(R.id.widget_running_group, if (running) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.widget_ends_at, if (running) View.VISIBLE else View.GONE)

        if (state is TimerState.Running) {
            views.countdown(R.id.widget_countdown, state)
            views.setTextViewText(
                R.id.widget_ends_at,
                context.getString(R.string.ends_at, TimeCalc.formatClock(state.endAt, ZoneId.systemDefault())),
            )
            val buttons = settings.timerButtons
            BUTTON_IDS.forEachIndexed { i, id ->
                if (i < buttons.size) {
                    views.setViewVisibility(id, View.VISIBLE)
                    views.setTextViewText(id, TimerService.buttonLabel(context, buttons[i]))
                    views.styleButton(context, id, buttons[i])
                    views.setOnClickPendingIntent(id, TimerService.buttonIntent(context, buttons[i], TimerService.REQ_WIDGET_BUTTON + i))
                } else {
                    views.setViewVisibility(id, View.GONE)
                }
            }
        } else {
            views.setTextViewText(R.id.widget_last_value, lastDuration(context, settings))
            views.setOnClickPendingIntent(
                R.id.widget_start, TimerService.startPendingIntent(context, settings.lastDurationMin, REQ_LARGE),
            )
            val presets = settings.presets
            PRESET_IDS.forEachIndexed { i, id ->
                if (i < presets.size) {
                    views.setViewVisibility(id, View.VISIBLE)
                    // Pills only show the number; "min" is implied, so six of them still fit.
                    views.setTextViewText(id, presets[i].toString())
                    views.setContentDescription(id, context.getString(R.string.minutes_only, presets[i]))
                    views.setOnClickPendingIntent(
                        id, TimerService.startPendingIntent(context, presets[i], TimerService.REQ_WIDGET_PRESET + i),
                    )
                } else {
                    views.setViewVisibility(id, View.GONE)
                }
            }
        }
        return views
    }

    private companion object {
        val PRESET_IDS = intArrayOf(
            R.id.widget_preset_1, R.id.widget_preset_2, R.id.widget_preset_3,
            R.id.widget_preset_4, R.id.widget_preset_5, R.id.widget_preset_6,
        )
        val BUTTON_IDS = intArrayOf(R.id.widget_button_1, R.id.widget_button_2, R.id.widget_button_3)
    }
}

/** Compact widget (2x1): last duration and start; countdown, first time button and stop while running. */
class CompactTimerWidget : BaseTimerWidget() {

    override fun build(context: Context, state: TimerState, settings: AppSettings): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_compact)
        views.setOnClickPendingIntent(R.id.widget_open, openApp(context))

        val running = state is TimerState.Running
        val idleViews = intArrayOf(R.id.widget_last_value, R.id.widget_start)
        idleViews.forEach { views.setViewVisibility(it, if (running) View.GONE else View.VISIBLE) }
        views.setViewVisibility(R.id.widget_countdown, if (running) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.widget_stop, if (running) View.VISIBLE else View.GONE)
        // While running the moon makes room for the countdown and the two buttons.
        views.setViewVisibility(R.id.widget_moon, if (running) View.GONE else View.VISIBLE)

        if (state is TimerState.Running) {
            views.countdown(R.id.widget_countdown, state)
            views.setOnClickPendingIntent(R.id.widget_stop, TimerService.buttonIntent(context, TimerButtons.STOP, REQ_COMPACT_STP))
            // The first configured time button (stop is already there, so skip stop buttons).
            val first = settings.timerButtons.firstOrNull { it != TimerButtons.STOP }
            if (first != null) {
                views.setViewVisibility(R.id.widget_button_1, View.VISIBLE)
                views.setTextViewText(R.id.widget_button_1, if (first > 0) "+$first" else "−${-first}")
                views.setContentDescription(R.id.widget_button_1, TimerService.buttonLabel(context, first))
                views.setOnClickPendingIntent(R.id.widget_button_1, TimerService.buttonIntent(context, first, REQ_COMPACT_BTN))
            } else {
                views.setViewVisibility(R.id.widget_button_1, View.GONE)
            }
        } else {
            views.setViewVisibility(R.id.widget_button_1, View.GONE)
            views.setTextViewText(R.id.widget_last_value, lastDuration(context, settings))
            views.setOnClickPendingIntent(
                R.id.widget_start, TimerService.startPendingIntent(context, settings.lastDurationMin, REQ_COMPACT),
            )
        }
        return views
    }
}

/** Small widget (1x1): one tap starts the last duration; while running it shows the countdown and opens the app. */
class SmallTimerWidget : BaseTimerWidget() {

    override fun build(context: Context, state: TimerState, settings: AppSettings): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_small)
        val running = state is TimerState.Running
        views.setViewVisibility(R.id.widget_last_value, if (running) View.GONE else View.VISIBLE)
        views.setViewVisibility(R.id.widget_countdown, if (running) View.VISIBLE else View.GONE)
        if (state is TimerState.Running) {
            views.countdown(R.id.widget_countdown, state)
            // Opening the app instead of stopping avoids ending the timer by accident.
            views.setOnClickPendingIntent(android.R.id.background, openApp(context))
        } else {
            views.setTextViewText(R.id.widget_last_value, lastDuration(context, settings))
            views.setOnClickPendingIntent(
                android.R.id.background, TimerService.startPendingIntent(context, settings.lastDurationMin, REQ_SMALL),
            )
        }
        return views
    }
}
