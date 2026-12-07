package de.jamdevlab.bonanox.screenshots

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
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
import de.jamdevlab.bonanox.ui.SettingsScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Store and README screenshots in English and German, written straight into the fastlane folder
 * (F-Droid reads them from there, the READMEs link to them).
 * Run with: ./gradlew recordRoborazziDebug -Pscreenshots --tests '*DocScreenshotTest*'
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DocScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private enum class Screen { DURATION, CLOCK, RUNNING, SETTINGS }

    private fun render(locale: String, screen: Screen) {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        TimerStore.load(ctx)
        val now = System.currentTimeMillis()
        TimerStore.set(
            ctx,
            if (screen == Screen.RUNNING) TimerState.Running(now - 18 * 60_000L, now + 27 * 60_000L + 12_000L)
            else TimerState.Idle,
        )
        val model = SettingsModel(AppSettings(ctx), ctx).apply {
            lastDurationMin = 45
            clockMode = screen == Screen.CLOCK
            // Relative to the real clock, so the screenshot shows a sensible "in 1 h ..." at any time of day.
            val nowMinute = java.time.LocalTime.now().let { it.hour * 60 + it.minute }
            lastClockMinute = (nowMinute + 90) / 30 * 30 % (24 * 60)
        }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BonaNoxTheme {
                if (screen == Screen.SETTINGS) {
                    // In the app the settings sit inside the home screen's dark box; mirror that here.
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        SettingsScreen(model, adminActive = false, onRemoveAdmin = {}, onRequestAdmin = {}, overlayAllowed = true, onRequestOverlay = {}, onBack = {})
                    }
                } else {
                    HomeScreen(model, previewIssues = emptyList())
                }
            }
        }
        compose.mainClock.advanceTimeBy(1_500)
        val n = screen.ordinal + 1
        compose.onRoot().captureRoboImage("../fastlane/metadata/android/$locale/images/phoneScreenshots/$n.png")
    }

    private val en = "en-US"
    private val de = "de-DE"

    @Test @Config(sdk = [35], qualifiers = "en-w400dp-h860dp-xxhdpi") fun enDuration() = render(en, Screen.DURATION)
    @Test @Config(sdk = [35], qualifiers = "en-w400dp-h860dp-xxhdpi") fun enClock() = render(en, Screen.CLOCK)
    @Test @Config(sdk = [35], qualifiers = "en-w400dp-h860dp-xxhdpi") fun enRunning() = render(en, Screen.RUNNING)
    @Test @Config(sdk = [35], qualifiers = "en-w400dp-h860dp-xxhdpi") fun enSettings() = render(en, Screen.SETTINGS)
    @Test @Config(sdk = [35], qualifiers = "de-w400dp-h860dp-xxhdpi") fun deDuration() = render(de, Screen.DURATION)
    @Test @Config(sdk = [35], qualifiers = "de-w400dp-h860dp-xxhdpi") fun deClock() = render(de, Screen.CLOCK)
    @Test @Config(sdk = [35], qualifiers = "de-w400dp-h860dp-xxhdpi") fun deRunning() = render(de, Screen.RUNNING)
    @Test @Config(sdk = [35], qualifiers = "de-w400dp-h860dp-xxhdpi") fun deSettings() = render(de, Screen.SETTINGS)
}
