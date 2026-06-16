package io.dev.mapaper.presentation.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.ui.component.panel.LandmarkRow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI tests for LandmarkPanelSheet content — specifically the LandmarkRow
 * (the navigate CTA element) which carries the "landmark_navigate_cta" testTag.
 *
 * LandmarkPanelSheet itself requires Hilt injection, so these tests render LandmarkRow
 * directly — it is the primary interactive element that carries the navigate testTag.
 */
@RunWith(AndroidJUnit4::class)
class LandmarkPanelSheetComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun testLandmark(id: String = "CL-001") = Landmark(
        id = id,
        nameEn = "Eiffel Tower",
        name = "Tour Eiffel",
        type = LandmarkType.country,
        country = "France",
        city = "Paris",
        lat = 48.8584,
        lng = 2.2945,
        zoom = 16.0,
        pitch = 60.0,
        bearing = 0.0,
        cameraMode = CameraMode.outdoor,
        featured = true,
    )

    @Test
    fun landmarkRowRendersWithNavigateCTATag() {
        composeTestRule.setContent {
            MapaperTheme {
                LandmarkRow(
                    landmark = testLandmark(),
                    onClick = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("landmark_navigate_cta").assertIsDisplayed()
    }

    @Test
    fun landmarkNavigateCtaTapInvokesCallback() {
        var tapped = false

        composeTestRule.setContent {
            MapaperTheme {
                LandmarkRow(
                    landmark = testLandmark(),
                    onClick = { tapped = true },
                )
            }
        }

        composeTestRule.onNodeWithTag("landmark_navigate_cta").performClick()
        assertTrue(tapped)
    }

    @Test
    fun multipleRowsAllCarryNavigateTag() {
        val landmarks = listOf(
            testLandmark("CL-001"),
            testLandmark("CL-002"),
            testLandmark("CL-003"),
        )

        composeTestRule.setContent {
            MapaperTheme {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(landmarks.size) { idx ->
                        LandmarkRow(
                            landmark = landmarks[idx],
                            onClick = {},
                        )
                    }
                }
            }
        }

        // All three rows should have the navigate cta tag (multiple matches expected)
        val nodes = composeTestRule.onAllNodesWithTag("landmark_navigate_cta")
        nodes[0].assertIsDisplayed()
        nodes[1].assertIsDisplayed()
        nodes[2].assertIsDisplayed()
    }
}
