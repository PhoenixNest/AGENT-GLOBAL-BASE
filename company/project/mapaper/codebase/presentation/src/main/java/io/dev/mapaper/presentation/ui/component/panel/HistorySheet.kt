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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.ui.component.common.ResponsiveSheet
import io.dev.mapaper.presentation.ui.state.HistoryEntryEnriched
import io.dev.mapaper.presentation.ui.state.lightPresetLabel
import io.dev.mapaper.presentation.ui.util.countryDisplayName
import io.dev.mapaper.presentation.ui.util.landmarkGradient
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
 * History sheet. Header is the cursive "History" title + ✕ close,
 * matching the prototype. Each row shows the landmark, its city/country, the **light preset** at
 * view time (not the filter), and a relative timestamp. Compact bottom sheet on phones,
 * left side-panel on the foldable inner screen via [ResponsiveSheet].
 */
@Composable
fun HistorySheet(
    panelViewModel: LandmarkPanelViewModel,
    onLandmarkSelected: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val historyState by panelViewModel.historyState.collectAsStateWithLifecycle()

    ResponsiveSheet(
        title = stringResource(R.string.panel_landmark_history_title),
        closeContentDescription = stringResource(R.string.panel_landmark_detail_close),
        onDismiss = onDismiss,
    ) {
        if (historyState.enrichedEntries.isEmpty()) {
            Text(
                text = stringResource(R.string.panel_landmark_history_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = ContentDisabled,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyColumn(modifier = Modifier.testTag("history_list")) {
                items(historyState.enrichedEntries, key = { it.entry.timestamp }) { enriched ->
                    val index = historyState.enrichedEntries.indexOf(enriched)
                    EnrichedHistoryRow(
                        enriched = enriched,
                        index = index,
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
    index: Int = 0,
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

    val rowCD = "${enriched.landmarkName}, ${countryDisplayName(enriched.landmarkCountry)}"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_row_$index")
            .semantics {
                contentDescription = rowCD
                role = Role.Button
            }
            .clickable(enabled = enriched.landmark != null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Thumbnail with gradient fallback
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
                    .background(landmarkGradient(enriched.entry.landmarkId)),
            )
        }

        // Enriched text data
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = enriched.landmarkName,
                style = MaterialTheme.typography.bodyLarge,
                color = ContentPrimary,
            )
            Text(
                text = "${enriched.landmarkCity}, ${countryDisplayName(enriched.landmarkCountry)}",
                style = MaterialTheme.typography.bodySmall,
                color = ContentSecondary,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            // Light preset at view time — not the filter
            Text(
                text = "${enriched.lightPresetEmoji} ${enriched.entry.lightPresetLabel()}",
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
