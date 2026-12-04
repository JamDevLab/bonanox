package de.jamdevlab.bonanox.screenshots

import android.app.Activity
import android.graphics.Color
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import de.jamdevlab.bonanox.AppSettings
import de.jamdevlab.bonanox.core.TimerState
import de.jamdevlab.bonanox.widget.BaseTimerWidget
import de.jamdevlab.bonanox.widget.CompactTimerWidget
import de.jamdevlab.bonanox.widget.SmallTimerWidget
import de.jamdevlab.bonanox.widget.TimerWidget
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders all widgets (idle and running) side by side on a wallpaper-like background
 * to build/widget-preview/widgets.png.
 * Run with: ./gradlew recordRoborazziDebug -Pscreenshots --tests '*WidgetPreviewTest*'
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "de-w420dp-h760dp-xxhdpi")
class WidgetPreviewTest {

    @Test
    fun allWidgets() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val settings = AppSettings(activity).apply { lastDurationMin = 45 }
        val now = System.currentTimeMillis()
        val running = TimerState.Running(now - 18 * 60_000L, now + 27 * 60_000L + 12_000L)
        val dp = activity.resources.displayMetrics.density

        val column = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(0x3A, 0x4A, 0x6A)) // stand-in for a wallpaper
            setPadding((16 * dp).toInt(), (16 * dp).toInt(), (16 * dp).toInt(), (16 * dp).toInt())
        }
        fun add(widget: BaseTimerWidget, state: TimerState, wDp: Int, hDp: Int) {
            val host = FrameLayout(activity)
            host.addView(widget.build(activity, state, settings).apply(activity, host))
            column.addView(host, LinearLayout.LayoutParams((wDp * dp).toInt(), (hDp * dp).toInt()).apply {
                bottomMargin = (12 * dp).toInt()
            })
        }
        add(TimerWidget(), TimerState.Idle, 360, 170)
        add(TimerWidget(), running, 360, 170)
        add(CompactTimerWidget(), TimerState.Idle, 180, 76)
        add(CompactTimerWidget(), running, 180, 76)
        val smallRow = LinearLayout(activity)
        for (state in listOf(TimerState.Idle, running)) {
            val host = FrameLayout(activity)
            host.addView(SmallTimerWidget().build(activity, state, settings).apply(activity, host))
            smallRow.addView(host, LinearLayout.LayoutParams((84 * dp).toInt(), (84 * dp).toInt()).apply {
                marginEnd = (12 * dp).toInt()
            })
        }
        column.addView(smallRow)
        activity.setContentView(column, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        column.captureRoboImage("build/widget-preview/widgets.png")
    }
}
