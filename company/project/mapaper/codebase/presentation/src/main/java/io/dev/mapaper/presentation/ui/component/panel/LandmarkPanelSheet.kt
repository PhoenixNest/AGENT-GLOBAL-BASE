package io.dev.mapaper.presentation.ui.component.panel

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.theme.SurfaceS2
import io.dev.mapaper.presentation.theme.SurfaceS3
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.LandmarkType

/**
 * Primary landmark browser — tabs (DF-008), country filter chips (DF-009),
 * country-grouped sticky headers (DF-016), thumbnails (DF-017).
 * Featured horizontal strip on the Landmarks tab shows thumbnails.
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

    var selectedTabIndex by remember { mutableStateOf(0) }

    val countryLandmarks = remember(panelState.allLandmarks) {
        panelState.allLandmarks.filter { it.type.name == "country" }
    }
    val transportLandmarks = remember(panelState.allLandmarks) {
        panelState.allLandmarks.filter { it.type.name == "transportation" }
    }
    val displayedLandmarks = if (selectedTabIndex == 0) countryLandmarks else transportLandmarks

    val countries = remember(displayedLandmarks) {
        listOf("") + displayedLandmarks.map { it.country }.distinct().sorted()
    }
    var selectedCountry by remember { mutableStateOf("") }
    LaunchedEffect(selectedTabIndex) { selectedCountry = "" }

    val filteredLandmarks = if (selectedCountry.isEmpty()) displayedLandmarks
    else displayedLandmarks.filter { it.country == selectedCountry }

    val groupedLandmarks = remember(filteredLandmarks) {
        filteredLandmarks.groupBy { it.country }.entries.sortedBy { it.key }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceS1,
        contentColor = ContentPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        // Tabs: Landmarks / Transport (DF-008)
        TabRow(selectedTabIndex = selectedTabIndex, containerColor = SurfaceS1) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text(stringResource(R.string.panel_landmark_tabs_landmarks)) },
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text(stringResource(R.string.panel_landmark_tabs_transport)) },
            )
        }

        // Country filter chips (DF-009) — only shown when multiple countries are present
        if (countries.size > 2) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(countries, key = { it.ifEmpty { "ALL" } }) { country ->
                    FilterChip(
                        selected = selectedCountry == country,
                        onClick = { selectedCountry = country },
                        label = {
                            Text(
                                if (country.isEmpty()) stringResource(R.string.panel_landmark_all_countries_chip)
                                else country,
                            )
                        },
                    )
                }
            }
        }

        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
            // Featured horizontal strip — Landmarks tab only (DF-017: thumbnails)
            if (selectedTabIndex == 0 && panelState.featured.isNotEmpty()) {
                item(key = "featured_heading") {
                    Text(
                        text = stringResource(R.string.panel_landmark_featured_heading),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 4.dp),
                    )
                }
                item(key = "featured_strip") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(panelState.featured, key = { "featured_${it.id}" }) { landmark ->
                            LandmarkCard(
                                landmark = landmark,
                                onClick = { onLandmarkSelected(landmark) },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Country-grouped list with sticky headers (DF-016)
            groupedLandmarks.forEach { (country, landmarks) ->
                if (selectedCountry.isEmpty()) {
                    stickyHeader(key = "header_$country") {
                        Text(
                            text = country,
                            style = MaterialTheme.typography.titleSmall,
                            color = ContentSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceS1)
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }
                }
                items(landmarks, key = { it.id }) { landmark ->
                    LandmarkRow(landmark = landmark, onClick = { onLandmarkSelected(landmark) })
                }
            }
        }
    }
}

/** Vertical card for Featured horizontal strip with thumbnail image (DF-017). */
@Composable
private fun LandmarkCard(
    landmark: Landmark,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap by produceState<android.graphics.Bitmap?>(null, landmark.id) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("images/${landmark.id}.png").use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
        }
    }

    Column(
        modifier = Modifier
            .width(120.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceS2)
            .clickable(onClick = onClick),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .background(SurfaceS3),
            )
        }
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                text = landmark.name,
                style = MaterialTheme.typography.bodySmall,
                color = ContentPrimary,
                maxLines = 2,
            )
            Text(
                text = landmark.country,
                style = MaterialTheme.typography.labelSmall,
                color = ContentSecondary,
            )
        }
    }
}

/** Row item with thumbnail on left for the grouped list (DF-017). */
@Composable
internal fun LandmarkRow(
    landmark: Landmark,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap by produceState<android.graphics.Bitmap?>(null, landmark.id) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("images/${landmark.id}.png").use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceS3),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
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
}

// ─── Previews ─────────────────────────────────────────────────────────────────

private fun previewLandmark() = io.dev.mapaper.domain.model.Landmark(
    id = "CL-001", nameEn = "Eiffel Tower", name = "Tour Eiffel",
    type = LandmarkType.country, country = "France", city = "Paris",
    lat = 48.8584, lng = 2.2945, zoom = 16.0, pitch = 60.0, bearing = 0.0,
    cameraMode = CameraMode.outdoor, featured = true,
)

@Preview(name = "LandmarkRow", showBackground = true, backgroundColor = 0xFF131316, widthDp = 390)
@Composable
private fun PreviewLandmarkRow() {
    MapaperTheme {
        LandmarkRow(landmark = previewLandmark(), onClick = {})
    }
}
