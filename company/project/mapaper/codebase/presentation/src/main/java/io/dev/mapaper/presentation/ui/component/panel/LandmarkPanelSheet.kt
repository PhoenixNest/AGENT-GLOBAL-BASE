package io.dev.mapaper.presentation.ui.component.panel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel

/**
 * Primary landmark browser panel (ADR-002 — no NavController; sheet state hoisted in MapScreen).
 * Shows a Featured horizontal strip, then the full landmark list grouped by type.
 * Landmark tap navigates the map and closes the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandmarkPanelSheet(
    panelViewModel: LandmarkPanelViewModel,
    onLandmarkSelected: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val panelState by panelViewModel.panelState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceS1,
        contentColor = ContentPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Text(
            text = stringResource(R.string.panel_landmark_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        // Featured horizontal strip — only shown when data is available
        if (panelState.featured.isNotEmpty()) {
            Text(
                text = stringResource(R.string.panel_landmark_featured_heading),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(panelState.featured, key = { it.id }) { landmark ->
                    LandmarkCard(
                        landmark = landmark,
                        onClick = { onLandmarkSelected(landmark) },
                    )
                }
            }
        }

        // Full list grouped by landmark type
        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
            val countryItems = panelState.allLandmarks.filter { it.type.name == "country" }
            if (countryItems.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.panel_landmark_country_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
                    )
                }
                items(countryItems, key = { it.id }) { landmark ->
                    LandmarkRow(landmark = landmark, onClick = { onLandmarkSelected(landmark) })
                }
            }

            val transportItems = panelState.allLandmarks.filter { it.type.name == "transportation" }
            if (transportItems.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.panel_landmark_transport_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
                    )
                }
                items(transportItems, key = { it.id }) { landmark ->
                    LandmarkRow(landmark = landmark, onClick = { onLandmarkSelected(landmark) })
                }
            }
        }
    }
}

/** Compact card for the Featured horizontal strip (IDS v1.1 §3.2). */
@Composable
private fun LandmarkCard(
    landmark: Landmark,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Text(
            text = landmark.name,
            style = MaterialTheme.typography.bodyMedium,
            color = ContentPrimary,
            maxLines = 2,
        )
        Text(
            text = landmark.country,
            style = MaterialTheme.typography.labelMedium,
            color = ContentSecondary,
        )
    }
}

/** Full-width row for the landmark list body (IDS v1.1 §3.3). */
@Composable
internal fun LandmarkRow(
    landmark: Landmark,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = landmark.name,
            style = MaterialTheme.typography.bodyLarge,
            color = ContentPrimary,
        )
        Text(
            text = "${landmark.city}, ${landmark.country}",
            style = MaterialTheme.typography.bodyMedium,
            color = ContentSecondary,
        )
    }
}
