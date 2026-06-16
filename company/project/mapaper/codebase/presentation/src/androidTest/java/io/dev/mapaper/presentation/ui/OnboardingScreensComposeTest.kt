package io.dev.mapaper.presentation.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.ui.screen.onboarding.FeaturesScreen
import io.dev.mapaper.presentation.ui.screen.onboarding.PickLandmarkScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI tests for onboarding screens.
 *
 * OnboardingHost requires Hilt injection, so these tests drive FeaturesScreen and
 * PickLandmarkScreen directly — they are stateless composables that accept callbacks.
 */
@RunWith(AndroidJUnit4::class)
class OnboardingScreensComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun heroLandmarks(): List<Landmark> = listOf(
        Landmark(
            id = "CL-001", nameEn = "Eiffel Tower", name = "Tour Eiffel",
            type = LandmarkType.country, country = "France", city = "Paris",
            lat = 48.8584, lng = 2.2945, zoom = 16.0, pitch = 60.0, bearing = 0.0,
            cameraMode = CameraMode.outdoor, featured = true,
        ),
        Landmark(
            id = "CL-002", nameEn = "Colosseum", name = "Colosseo",
            type = LandmarkType.country, country = "Italy", city = "Rome",
            lat = 41.8902, lng = 12.4922, zoom = 16.0, pitch = 45.0, bearing = 0.0,
            cameraMode = CameraMode.outdoor, featured = true,
        ),
        Landmark(
            id = "CL-003", nameEn = "Sagrada Familia", name = "Sagrada Família",
            type = LandmarkType.country, country = "Spain", city = "Barcelona",
            lat = 41.4036, lng = 2.1744, zoom = 16.0, pitch = 45.0, bearing = 0.0,
            cameraMode = CameraMode.outdoor, featured = true,
        ),
    )

    @Test
    fun featuresScreenNextButtonIsDisplayed() {
        composeTestRule.setContent {
            MapaperTheme {
                FeaturesScreen(
                    onChooseLandmark = {},
                    onBack = {},
                    onSkip = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("onboarding_next_button").assertIsDisplayed()
    }

    @Test
    fun featuresScreenNextButtonTapInvokesCallback() {
        var nextTapped = false

        composeTestRule.setContent {
            MapaperTheme {
                FeaturesScreen(
                    onChooseLandmark = { nextTapped = true },
                    onBack = {},
                    onSkip = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        assertTrue(nextTapped)
    }

    @Test
    fun pickLandmarkScreenTilesRenderWithCorrectTags() {
        val landmarks = heroLandmarks()

        composeTestRule.setContent {
            MapaperTheme {
                PickLandmarkScreen(
                    heroLandmarks = landmarks,
                    selectedLandmarkId = null,
                    isLoading = false,
                    onTileTap = {},
                    onStartExploring = {},
                    onBack = {},
                )
            }
        }

        landmarks.forEach { landmark ->
            composeTestRule.onNodeWithTag("onboarding_landmark_${landmark.id}").assertIsDisplayed()
        }
    }

    @Test
    fun pickLandmarkScreenTileTapInvokesCallback() {
        val landmarks = heroLandmarks()
        var selectedId: String? = null

        composeTestRule.setContent {
            MapaperTheme {
                val selected = remember { mutableStateOf<String?>(null) }
                PickLandmarkScreen(
                    heroLandmarks = landmarks,
                    selectedLandmarkId = selected.value,
                    isLoading = false,
                    onTileTap = {
                        selected.value = it
                        selectedId = it
                    },
                    onStartExploring = {},
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("onboarding_landmark_CL-002").performClick()
        assertEquals("CL-002", selectedId)
    }
}
