package io.dev.mapaper.presentation.ui.component.panel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.theme.PillShape
import io.dev.mapaper.presentation.theme.PrimaryBorder
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.component.common.MapaperSheetHeader
import io.dev.mapaper.presentation.ui.component.common.ResponsiveSheet
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import kotlinx.coroutines.delay

/**
 * Search sheet — bespoke cursive title + circular close, RESULTS(N) header,
 * thumbnails in results via LandmarkRow, debounce 150 ms. Renders as a compact
 * bottom sheet on phones and a left side-panel on the foldable inner screen via [ResponsiveSheet].
 */
@Composable
fun SearchSheet(
    panelViewModel: LandmarkPanelViewModel,
    onLandmarkSelected: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val searchState by panelViewModel.searchState.collectAsStateWithLifecycle()
    var queryText by remember { mutableStateOf("") }

    // Debounce the query by 150 ms before searching
    LaunchedEffect(queryText) {
        delay(150L)
        panelViewModel.onSearchQueryChanged(queryText)
    }

    ResponsiveSheet(
        title = stringResource(R.string.search_title),
        closeContentDescription = stringResource(R.string.panel_landmark_detail_close),
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            value = queryText,
            onValueChange = { queryText = it },
            placeholder = { Text(stringResource(R.string.panel_landmark_search_hint)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = AmberBronze,
                )
            },
            trailingIcon = if (queryText.isNotEmpty()) {
                {
                    IconButton(onClick = { queryText = "" }) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.search_clear),
                            tint = AmberBronze,
                        )
                    }
                }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_query_input")
                .padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true,
            shape = PillShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AmberBronze,
                unfocusedBorderColor = PrimaryBorder,
                cursorColor = AmberBronze,
                focusedTextColor = ContentPrimary,
                unfocusedTextColor = ContentPrimary,
                focusedPlaceholderColor = ContentSecondary,
                unfocusedPlaceholderColor = ContentSecondary,
            ),
        )

        // RESULTS(N) header — only shown when a query is active
        if (queryText.isNotEmpty()) {
            Text(
                text = stringResource(R.string.search_results_header, searchState.results.size),
                style = MaterialTheme.typography.labelMedium,
                color = ContentSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        // Results list — LandmarkRow loads its own thumbnail (same package)
        LazyColumn(modifier = Modifier.testTag("search_results_list")) {
            items(searchState.results, key = { it.id }) { landmark ->
                LandmarkRow(landmark = landmark, onClick = { onLandmarkSelected(landmark) })
            }
        }
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

/** Static preview of the Search sheet header + input field (no ViewModel required). */
@Preview(name = "SearchSheet — empty", showBackground = true, backgroundColor = 0xFF131316, widthDp = 390)
@Composable
private fun PreviewSearchSheetEmpty() {
    MapaperTheme {
        Surface(color = SurfaceS1) {
            Column {
                MapaperSheetHeader(title = "Search", closeContentDescription = "Close", onClose = {})
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text(stringResource(R.string.panel_landmark_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = AmberBronze,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    singleLine = true,
                    shape = PillShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberBronze,
                        unfocusedBorderColor = PrimaryBorder,
                        cursorColor = AmberBronze,
                        focusedTextColor = ContentPrimary,
                        unfocusedTextColor = ContentPrimary,
                        focusedPlaceholderColor = ContentSecondary,
                        unfocusedPlaceholderColor = ContentSecondary,
                    ),
                )
            }
        }
    }
}
