package de.jamdevlab.bonanox.screenshots

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import de.jamdevlab.bonanox.AppSettings
import de.jamdevlab.bonanox.core.TimerState
import de.jamdevlab.bonanox.service.TimerStore
import de.jamdevlab.bonanox.ui.BonaNoxTheme
import de.jamdevlab.bonanox.ui.HomeScreen
import de.jamdevlab.bonanox.ui.SettingsModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the start animation frame by frame to build/start-animation/ (for reviewing motion).
 * Run with: ./gradlew recordRoborazziDebug -Pscreenshots --tests '*StartAnimationFramesTest*'
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "de-w400dp-h860dp-mdpi")
class StartAnimationFramesTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun startAnimation() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        TimerStore.load(ctx)
        TimerStore.set(ctx, TimerState.Idle)
        val model = SettingsModel(AppSettings(ctx), ctx).apply { lastDurationMin = 45; clockMode = false }
        compose.mainClock.autoAdvance = false
        compose.setContent { BonaNoxTheme { HomeScreen(model, previewIssues = emptyList()) } }
        compose.mainClock.advanceTimeBy(500)
        compose.onRoot().captureRoboImage("build/start-animation/f00.png")
        val now = System.currentTimeMillis()
        TimerStore.set(ctx, TimerState.Running(now, now + 45 * 60_000L))
        for (i in 1..14) {
            compose.mainClock.advanceTimeBy(100)
            compose.onRoot().captureRoboImage("build/start-animation/f%02d.png".format(i))
        }
    }
}
