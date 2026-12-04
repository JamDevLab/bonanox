package de.jamdevlab.bonanox.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Regression: switching to Material You used to throw the user out of the settings screen. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "en")
class StyleSwitchTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun switchingStylesKeepsSettingsOpen() {
        rule.onNodeWithContentDescription("Settings").performClick()
        for (style in listOf("Material You", "Black", "Material You", "Night")) {
            rule.onNodeWithText(style).performScrollTo().performClick()
            rule.waitForIdle()
            rule.onNodeWithText("Appearance").assertExists()
        }
    }
}
