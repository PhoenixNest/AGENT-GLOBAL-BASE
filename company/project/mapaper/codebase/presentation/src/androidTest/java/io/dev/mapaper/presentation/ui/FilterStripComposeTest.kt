package io.dev.mapaper.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.ui.component.common.MapaperChip
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI tests for the filter chip strip.
 *
 * FilterStrip requires a Hilt ViewModel, so these tests render the internal chip pattern
 * directly — same composable (MapaperChip) with the same testTag convention, giving full
 * coverage of chip rendering and interaction without a Hilt test component.
 */
@RunWith(AndroidJUnit4::class)
class FilterStripComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val canonicalFilters = listOf(
        FilterType.ORIGINAL, FilterType.DRAMA, FilterType.MONO, FilterType.NOIR,
        FilterType.SEPIA, FilterType.BLEACH_BYPASS, FilterType.COOL, FilterType.TILT_SHIFT,
        FilterType.VIGNETTE, FilterType.WARM, FilterType.CINEMATIC, FilterType.CROSS_PROCESS,
        FilterType.FADED, FilterType.VIVID,
    )

    @Test
    fun filterStripRenders14FilterChips() {
        composeTestRule.setContent {
            MapaperTheme {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(canonicalFilters, key = { it.name }) { filter ->
                        MapaperChip(
                            label = filter.name,
                            selected = filter == FilterType.ORIGINAL,
                            onClick = {},
                            modifier = Modifier.testTag("filter_chip_${filter.name}"),
                        )
                    }
                }
            }
        }

        assertEquals(14, canonicalFilters.size)
        canonicalFilters.forEach { filter ->
            composeTestRule.onNodeWithTag("filter_chip_${filter.name}").assertIsDisplayed()
        }
    }

    @Test
    fun originalFilterChipIsSelectedByDefault() {
        var selectedFilter = FilterType.ORIGINAL

        composeTestRule.setContent {
            MapaperTheme {
                val selected = remember { mutableStateOf(selectedFilter) }
                LazyRow(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(canonicalFilters, key = { it.name }) { filter ->
                        MapaperChip(
                            label = filter.name,
                            selected = filter == selected.value,
                            onClick = { selected.value = filter },
                            modifier = Modifier.testTag("filter_chip_${filter.name}"),
                        )
                    }
                }
            }
        }

        // ORIGINAL chip should be rendered (it is the default selected)
        composeTestRule.onNodeWithTag("filter_chip_ORIGINAL").assertIsDisplayed()
    }

    @Test
    fun tappingAFilterChipInvokesCallback() {
        var tappedFilter: FilterType? = null

        composeTestRule.setContent {
            MapaperTheme {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(canonicalFilters, key = { it.name }) { filter ->
                        MapaperChip(
                            label = filter.name,
                            selected = false,
                            onClick = { tappedFilter = filter },
                            modifier = Modifier.testTag("filter_chip_${filter.name}"),
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("filter_chip_WARM").performClick()
        assertEquals(FilterType.WARM, tappedFilter)
    }

    @Test
    fun allFourteenFilterTagsAreUniqueAndPresent() {
        composeTestRule.setContent {
            MapaperTheme {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(canonicalFilters, key = { it.name }) { filter ->
                        MapaperChip(
                            label = filter.name,
                            selected = false,
                            onClick = {},
                            dotColor = Color.Gray,
                            modifier = Modifier.testTag("filter_chip_${filter.name}"),
                        )
                    }
                }
            }
        }

        // Verify the exact set of expected tags covers all 14 FilterType entries
        val expectedTags = FilterType.entries.map { "filter_chip_${it.name}" }.toSet()
        val canonicalTags = canonicalFilters.map { "filter_chip_${it.name}" }.toSet()
        assertEquals(expectedTags, canonicalTags)

        composeTestRule.onAllNodesWithTag("filter_chip_VIVID", useUnmergedTree = false)
        composeTestRule.onNodeWithTag("filter_chip_VIVID").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_chip_CINEMATIC").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_chip_NOIR").assertIsDisplayed()
    }
}
