package io.dev.mapaper.presentation.ui.component.panel

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.theme.SurfaceS3
import io.dev.mapaper.presentation.ui.state.HistoryEntryEnriched
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.model.HistoryEntryType
import io.dev.mapaper.domain.model.HistoryEntry

/**
 * History sheet — uses enrichedEntries for landmark names + relative times (DF-007),
 * thumbnails (DF-017), tappable rows with onLandmarkSelected callback (DF-019).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
    panelViewModel: LandmarkPanelViewModel,
    onLandmarkSelected: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val historyState by panelViewModel.historyState.collectAsStateWithLifecycle()

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceS1) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.panel_landmark_history_heading),
                style = MaterialTheme.typography.headlineMedium,
            )
            if (historyState.entries.isNotEmpty()) {
                TextButton(onClick = panelViewModel::clearHistory) {
                    Text(stringResource(R.string.panel_landmark_history_clear_action))
                }
            }
        }

        if (historyState.enrichedEntries.isEmpty()) {
            Text(
                text = stringResource(R.string.panel_landmark_history_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = ContentDisabled,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyColumn {
                items(historyState.enrichedEntries, key = { it.entry.timestamp }) { enriched ->
                    EnrichedHistoryRow(
                        enriched = enriched,
                        onClick = {
                            enriched.landmark?.let { onLandmarkSelected(it) }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun EnrichedHistoryRow(
    enriched: HistoryEntryEnriched,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val landmarkId = enriched.landmark?.id
    val bitmap by produceState<android.graphics.Bitmap?>(null, landmarkId) {
        if (landmarkId != null) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    context.assets.open("images/$landmarkId.png").use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enriched.landmark != null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Thumbnail (DF-017)
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceS3),
            )
        }

        // Enriched text data (DF-007)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = enriched.landmarkName,
                style = MaterialTheme.typography.bodyLarge,
                color = ContentPrimary,
            )
            Text(
                text = "${enriched.landmarkCity}, ${enriched.landmarkCountry}",
                style = MaterialTheme.typography.bodySmall,
                color = ContentSecondary,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${enriched.lightPresetEmoji} ${enriched.filterLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = ContentSecondary,
            )
            Text(
                text = enriched.relativeTime,
                style = MaterialTheme.typography.labelSmall,
                color = ContentSecondary,
            )
        }
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

private fun previewEnrichedEntry() = HistoryEntryEnriched(
    entry = HistoryEntry(
        landmarkId = "CL-001",
        filterIndex = 1,
        timestamp = System.currentTimeMillis() - 120_000L,
        entryType = HistoryEntryType.VIEW,
        lightPreset = LightPreset.DUSK,
    ),
    landmark = io.dev.mapaper.domain.model.Landmark(
        id = "CL-001", nameEn = "Eiffel Tower", name = "Tour Eiffel",
        type = LandmarkType.country, country = "France", city = "Paris",
        lat = 48.8584, lng = 2.2945, zoom = 16.0, pitch = 60.0, bearing = 0.0,
        cameraMode = CameraMode.outdoor, featured = true,
    ),
    landmarkName = "Tour Eiffel",
    landmarkCity = "Paris",
    landmarkCountry = "France",
    filterLabel = "Warm",
    lightPresetEmoji = "🌆",
    relativeTime = "2 min ago",
)

@Preview(name = "HistoryRow — sample entry", showBackground = true, backgroundColor = 0xFF131316, widthDp = 390)
@Composable
private fun PreviewEnrichedHistoryRow() {
    MapaperTheme {
        EnrichedHistoryRow(enriched = previewEnrichedEntry(), onClick = {})
    }
}
