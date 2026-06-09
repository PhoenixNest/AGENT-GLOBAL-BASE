package io.dev.mapaper.presentation.ui.screen

import android.graphics.RenderEffect
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.ui.component.connectivity.ConnectivityOverlay
import io.dev.mapaper.presentation.ui.component.fab.MapFabStack
import io.dev.mapaper.presentation.ui.component.filter.FilterStrip
import io.dev.mapaper.presentation.ui.component.map.AttributionChip
import io.dev.mapaper.presentation.ui.component.map.MapboxMapContent
import io.dev.mapaper.presentation.ui.component.map.NowPill
import io.dev.mapaper.presentation.ui.component.panel.HistorySheet
import io.dev.mapaper.presentation.ui.component.panel.LandmarkDetailSheet
import io.dev.mapaper.presentation.ui.component.panel.LandmarkPanelSheet
import io.dev.mapaper.presentation.ui.component.panel.SearchSheet
import io.dev.mapaper.presentation.ui.component.settings.SettingsSheet
import io.dev.mapaper.presentation.ui.state.toEmoji
import io.dev.mapaper.presentation.ui.viewmodel.FilterViewModel
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import io.dev.mapaper.presentation.ui.viewmodel.MapViewModel
import io.dev.mapaper.presentation.ui.viewmodel.SettingsViewModel

/**
 * Root screen composable (ADR-002 Single Activity — no NavController).
 * Hosts the fullscreen Mapbox canvas, AGSL filter overlay, chrome layer (DF-001 to DF-005),
 * and all ModalBottomSheet panels. All chrome visibility is hoisted here.
 */
@Composable
fun MapScreen(
    mapViewModel: MapViewModel = hiltViewModel(),
    landmarkPanelViewModel: LandmarkPanelViewModel = hiltViewModel(),
    filterViewModel: FilterViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
) {
    val mapUiState by mapViewModel.uiState.collectAsStateWithLifecycle()
    val filterUiState by filterViewModel.uiState.collectAsStateWithLifecycle()
    val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    // One sheet open at a time (P3-RISK-04)
    var showLandmarkPanel by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showLandmarkDetail by remember { mutableStateOf(false) }
    var selectedLandmarkForDetail by remember { mutableStateOf<Landmark?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {

        // Map canvas wrapped in active AGSL filter RenderEffect (ADR-003)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .applyFilterEffect(filterUiState.selectedFilter, filterViewModel),
        ) {
            MapboxMapContent(
                mapUiState = mapUiState,
                settingsUiState = settingsUiState,
                isChromeVisible = mapUiState.isChromeVisible,
                onMapReady = mapViewModel::onMapReady,
                onMapTap = { mapViewModel.showChrome(settingsUiState.autoHideControls) },
                onLandmarkSelected = mapViewModel::navigateToLandmark,
                onNameplateTap = {
                    mapUiState.currentLandmark?.let {
                        selectedLandmarkForDetail = it
                        showLandmarkDetail = true
                    }
                },
            )
        }

        // Chrome: FilterStrip stacked above FAB dock (DF-001..DF-005 chrome layer)
        AnimatedVisibility(
            visible = mapUiState.isChromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FilterStrip(
                        filterViewModel = filterViewModel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    MapFabStack(
                        onRandomLandmark = mapViewModel::randomLandmark,
                        onSearchLandmarks = { showSearch = true },
                        onSaveWallpaper = mapViewModel::startSave,
                        onHistoryLandmarks = { showHistory = true },
                        onOpenSettings = { showSettings = true },
                        onPeekPill = { showLandmarkPanel = true },
                    )
                }
            }
        }

        // NowPill — ambient pill, top-left, not chrome-gated (DF-003)
        mapUiState.currentLandmark?.let { landmark ->
            NowPill(
                city = landmark.city,
                lightPresetEmoji = mapUiState.lightPreset.toEmoji(),
                isChromeVisible = mapUiState.isChromeVisible,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 24.dp),
            )
        }

        // AttributionChip — always present, bottom-left, Mapbox ToS §2.4 (DF-004)
        AttributionChip(
            isChromeVisible = mapUiState.isChromeVisible,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 20.dp),
        )

        // Connectivity banner — always active, not chrome-gated (NFR-NET-01)
        ConnectivityOverlay(modifier = Modifier.align(Alignment.TopCenter))
    }

    // ModalBottomSheets rendered outside Box so they float above all content
    if (showLandmarkPanel) {
        LandmarkPanelSheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                selectedLandmarkForDetail = landmark
                showLandmarkDetail = true
                showLandmarkPanel = false
            },
            onDismiss = { showLandmarkPanel = false },
        )
    }
    if (showSearch) {
        SearchSheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                selectedLandmarkForDetail = landmark
                showLandmarkDetail = true
                showSearch = false
            },
            onDismiss = { showSearch = false },
        )
    }
    if (showHistory) {
        HistorySheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                mapViewModel.navigateToLandmark(landmark)
                showHistory = false
            },
            onDismiss = { showHistory = false },
        )
    }
    if (showSettings) {
        SettingsSheet(
            settingsViewModel = settingsViewModel,
            onDismiss = { showSettings = false },
        )
    }
    selectedLandmarkForDetail?.let { landmark ->
        if (showLandmarkDetail) {
            LandmarkDetailSheet(
                landmark = landmark,
                onNavigateToLandmark = { l ->
                    mapViewModel.navigateToLandmark(l)
                    showLandmarkDetail = false
                    selectedLandmarkForDetail = null
                },
                onDismiss = {
                    showLandmarkDetail = false
                    selectedLandmarkForDetail = null
                },
            )
        }
    }
}

/**
 * Applies the AGSL RuntimeShader as a Compose RenderEffect wrapping the map canvas.
 * Returns an unmodified Modifier for ORIGINAL to avoid GPU compositing overhead.
 * RenderEffect requires API 31+ — always available since minSdk = 33 (ADR-001).
 */
@Composable
private fun Modifier.applyFilterEffect(
    filter: FilterType,
    filterViewModel: FilterViewModel,
): Modifier {
    if (filter == FilterType.ORIGINAL) return this
    val shader = filterViewModel.shaders[filter] ?: return this
    return this.then(
        Modifier.graphicsLayer {
            renderEffect = RenderEffect
                .createRuntimeShaderEffect(shader, "image")
                .asComposeRenderEffect()
        },
    )
}
