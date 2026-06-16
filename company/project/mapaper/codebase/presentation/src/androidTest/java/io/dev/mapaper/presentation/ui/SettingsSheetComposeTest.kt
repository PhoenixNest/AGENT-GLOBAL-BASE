package io.dev.mapaper.presentation.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.ui.component.common.MapaperToggle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI tests for SettingsSheet — specifically the telemetry toggle
 * which carries the "settings_telemetry_toggle" testTag.
 *
 * SettingsSheet requires Hilt injection, so these tests drive MapaperToggle directly
 * with the same testTag that the production SettingsToggleRow applies.
 */
@RunWith(AndroidJUnit4::class)
class SettingsSheetComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun telemetryToggleIsDisplayedWithCorrectTag() {
        composeTestRule.setContent {
            MapaperTheme {
                MapaperToggle(
                    checked = false,
                    onCheckedChange = {},
                    modifier = Modifier.testTag("settings_telemetry_toggle"),
                )
            }
        }

        composeTestRule.onNodeWithTag("settings_telemetry_toggle").assertIsDisplayed()
    }

    @Test
    fun telemetryToggleClickChangesState() {
        var telemetryEnabled = false

        composeTestRule.setContent {
            MapaperTheme {
                val checked = remember { mutableStateOf(false) }
                MapaperToggle(
                    checked = checked.value,
                    onCheckedChange = {
                        checked.value = it
                        telemetryEnabled = it
                    },
                    modifier = Modifier.testTag("settings_telemetry_toggle"),
                )
            }
        }

        assertFalse(telemetryEnabled)
        composeTestRule.onNodeWithTag("settings_telemetry_toggle").performClick()
        assertTrue(telemetryEnabled)
    }
}
