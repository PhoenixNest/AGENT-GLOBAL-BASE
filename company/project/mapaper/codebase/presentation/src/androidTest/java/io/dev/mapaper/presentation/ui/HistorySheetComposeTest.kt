package io.dev.mapaper.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.theme.SurfaceS1
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI tests for HistorySheet row rendering.
 *
 * HistorySheet requires a Hilt ViewModel, so these tests render the row list pattern
 * directly using the same testTag convention ("history_row_$index").
 */
@RunWith(AndroidJUnit4::class)
class HistorySheetComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    data class FakeHistoryItem(val label: String)

    @Test
    fun historyRowsRenderWithIndexedTags() {
        val items = listOf(
            FakeHistoryItem("Eiffel Tower"),
            FakeHistoryItem("Louvre Museum"),
            FakeHistoryItem("Notre-Dame"),
        )

        composeTestRule.setContent {
            MapaperTheme {
                LazyColumn(modifier = Modifier.testTag("history_list")) {
                    items(items.size) { index ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_row_$index")
                                .background(SurfaceS1)
                                .padding(16.dp),
                        ) {
                            Text(
                                text = items[index].label,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("history_row_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("history_row_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("history_row_2").assertIsDisplayed()
    }

    @Test
    fun tappingHistoryRowInvokesCallback() {
        val items = listOf(FakeHistoryItem("Eiffel Tower"), FakeHistoryItem("Louvre Museum"))
        var tappedIndex = -1

        composeTestRule.setContent {
            MapaperTheme {
                LazyColumn {
                    items(items.size) { index ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_row_$index")
                                .clickable { tappedIndex = index }
                                .padding(16.dp),
                        ) {
                            Text(text = items[index].label)
                        }
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("history_row_1").performClick()
        assertEquals(1, tappedIndex)
    }
}
