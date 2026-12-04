package app.dusk.sleeptimer.screenshots

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.dusk.sleeptimer.AppSettings
import app.dusk.sleeptimer.core.TimerState
import app.dusk.sleeptimer.service.TimerStore
import app.dusk.sleeptimer.ui.DesignStyle
import app.dusk.sleeptimer.ui.DuskTheme
import app.dusk.sleeptimer.ui.HomeScreen
import app.dusk.sleeptimer.ui.SettingsModel
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the main screen in every design style (idle and running) to build/design-preview/.
 * Run with: ./gradlew recordRoborazziDebug -Pscreenshots --tests '*DesignPreviewTest*'
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "de-w400dp-h860dp-xxhdpi")
class DesignPreviewTest {

    @get:Rule
    val compose = createComposeRule()

    private fun render(style: DesignStyle, running: Boolean) {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        TimerStore.load(ctx)
        val now = System.currentTimeMillis()
        TimerStore.set(
            ctx,
            if (running) TimerState.Running(now - 18 * 60_000L, now + 27 * 60_000L + 12_000L) else TimerState.Idle,
        )
        val model = SettingsModel(AppSettings(ctx), ctx).apply { lastDurationMin = 45 }
        // Freeze time so endless animations and the clock ticker don't keep the test busy.
        compose.mainClock.autoAdvance = false
        compose.setContent {
            DuskTheme(dynamicColor = false, style = style) {
                HomeScreen(model, previewIssues = emptyList())
            }
        }
        compose.mainClock.advanceTimeBy(1_500)
        val name = style.name.lowercase() + if (running) "-running" else "-idle"
        compose.onRoot().captureRoboImage("build/design-preview/$name.png")
    }

    @Test fun nightIdle() = render(DesignStyle.NIGHT, false)
    @Test fun nightRunning() = render(DesignStyle.NIGHT, true)
    @Test fun flatIdle() = render(DesignStyle.FLAT, false)
    @Test fun flatRunning() = render(DesignStyle.FLAT, true)
    @Test fun amoledIdle() = render(DesignStyle.AMOLED, false)
    @Test fun amoledRunning() = render(DesignStyle.AMOLED, true)
    @Test fun amberIdle() = render(DesignStyle.AMBER, false)
    @Test fun amberRunning() = render(DesignStyle.AMBER, true)
    @Test fun monoIdle() = render(DesignStyle.MONO, false)
    @Test fun monoRunning() = render(DesignStyle.MONO, true)
}
