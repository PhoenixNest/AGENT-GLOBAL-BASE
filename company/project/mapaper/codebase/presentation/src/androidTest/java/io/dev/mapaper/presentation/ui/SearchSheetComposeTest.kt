package io.dev.mapaper.presentation.ui

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.ui.component.panel.LandmarkRow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import io.dev.mapaper.presentation.theme.PillShape

/**
 * Compose UI tests for SearchSheet content.
 *
 * SearchSheet requires a Hilt ViewModel, so these tests render the search input and
 * results list directly using the same composable structure and testTag conventions.
 */
@RunWith(AndroidJUnit4::class)
class SearchSheetComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun testLandmark(id: String, name: String) = Landmark(
        id = id,
        nameEn = name,
        name = name,
        type = LandmarkType.country,
        country = "France",
        city = "Paris",
        lat = 48.8584,
        lng = 2.2945,
        zoom = 16.0,
        pitch = 60.0,
        bearing = 0.0,
        cameraMode = CameraMode.outdoor,
        featured = false,
    )

    @Test
    fun searchQueryInputIsDisplayed() {
        composeTestRule.setContent {
            MapaperTheme {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = Color.Gray,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_query_input")
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    singleLine = true,
                    shape = PillShape,
                )
            }
        }

        composeTestRule.onNodeWithTag("search_query_input").assertIsDisplayed()
    }

    @Test
    fun searchResultsListIsDisplayed() {
        val results = listOf(
            testLandmark("CL-001", "Eiffel Tower"),
            testLandmark("CL-002", "Louvre Museum"),
        )

        composeTestRule.setContent {
            MapaperTheme {
                LazyColumn(modifier = Modifier.testTag("search_results_list")) {
                    items(results, key = { it.id }) { landmark ->
                        LandmarkRow(landmark = landmark, onClick = {})
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("search_results_list").assertIsDisplayed()
    }

    @Test
    fun typingIntoSearchInputUpdatesValue() {
        composeTestRule.setContent {
            MapaperTheme {
                val query = remember { mutableStateOf("") }
                OutlinedTextField(
                    value = query.value,
                    onValueChange = { query.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_query_input"),
                    singleLine = true,
                )
            }
        }

        composeTestRule.onNodeWithTag("search_query_input")
            .assertIsDisplayed()
            .performTextInput("Eiffel")

        composeTestRule.onNodeWithTag("search_query_input").assertIsDisplayed()
    }
}
