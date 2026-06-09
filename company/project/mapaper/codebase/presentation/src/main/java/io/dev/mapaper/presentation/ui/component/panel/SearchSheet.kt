package io.dev.mapaper.presentation.ui.component.panel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import kotlinx.coroutines.delay
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface

/**
 * Search sheet — title + ✕ close (DF-014), RESULTS(N) header (DF-015),
 * thumbnails in results via LandmarkRow (DF-017), debounce 150 ms (DF-021).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSheet(
    panelViewModel: LandmarkPanelViewModel,
    onLandmarkSelected: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val searchState by panelViewModel.searchState.collectAsStateWithLifecycle()
    var queryText by remember { mutableStateOf("") }

    // DF-021: debounce corrected to 150 ms (was 300 ms)
    LaunchedEffect(queryText) {
        delay(150L)
        panelViewModel.onSearchQueryChanged(queryText)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceS1) {
        // DF-014: Title row with ✕ close button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.search_title),
                style = MaterialTheme.typography.headlineMedium,
                color = ContentPrimary,
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = null,
                    tint = ContentPrimary,
                )
            }
        }

        OutlinedTextField(
            value = queryText,
            onValueChange = { queryText = it },
            placeholder = { Text(stringResource(R.string.panel_landmark_search_hint)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true,
        )

        // DF-015: RESULTS(N) header — only shown when a query is active
        if (queryText.isNotEmpty()) {
            Text(
                text = stringResource(R.string.search_results_header, searchState.results.size),
                style = MaterialTheme.typography.labelMedium,
                color = ContentSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        // Results list — LandmarkRow loads its own thumbnail (DF-017, same package)
        LazyColumn {
            items(searchState.results, key = { it.id }) { landmark ->
                LandmarkRow(
                    landmark = landmark,
                    onClick = { onLandmarkSelected(landmark) },
                )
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ContentPrimary,
                    )
                    IconButton(onClick = {}) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = null,
                            tint = ContentPrimary,
                        )
                    }
                }
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text("Search landmarks…") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    singleLine = true,
                )
            }
        }
    }
}
