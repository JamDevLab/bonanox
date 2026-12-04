package de.jamdevlab.bonanox.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Tapping "when the timer ends" on the home screen opens the settings scrolled to that section. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "en-w400dp-h860dp")
class EndActionsJumpTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun endActionsOpenSettingsAtEndSection() {
        // Setup hint cards can push the card below the screen, so scroll to it first.
        rule.onAllNodesWithText("When the timer ends", substring = true).onFirst().performScrollTo().performClick()
        rule.waitForIdle()
        // The lock switch sits low in that section and is off screen without the jump.
        rule.onNodeWithText("Lock screen").assertIsDisplayed()
        // The first section was scrolled away.
        rule.onNodeWithText("Quick presets").assertDoesNotExistOrNotDisplayed()
    }
}

private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertDoesNotExistOrNotDisplayed() {
    try { assertIsDisplayed() } catch (_: AssertionError) { return }
    throw AssertionError("node is still displayed")
}
