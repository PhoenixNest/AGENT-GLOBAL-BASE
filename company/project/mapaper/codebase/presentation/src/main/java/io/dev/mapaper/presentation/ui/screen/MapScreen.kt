package io.dev.mapaper.presentation.ui.screen

import android.graphics.RenderEffect
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import io.dev.mapaper.presentation.ui.component.connectivity.ConnectivityOverlay
import io.dev.mapaper.presentation.ui.component.fab.MapFabStack
import io.dev.mapaper.presentation.ui.component.filter.FilterStrip
import io.dev.mapaper.presentation.ui.component.map.MapboxMapContent
import io.dev.mapaper.presentation.ui.component.panel.HistorySheet
import io.dev.mapaper.presentation.ui.component.panel.LandmarkPanelSheet
import io.dev.mapaper.presentation.ui.component.panel.SearchSheet
import io.dev.mapaper.presentation.ui.component.settings.SettingsSheet
import io.dev.mapaper.presentation.ui.viewmodel.FilterViewModel
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import io.dev.mapaper.presentation.ui.viewmodel.MapViewModel
import io.dev.mapaper.presentation.ui.viewmodel.SettingsViewModel

/**
 * Root screen composable (ADR-002 Single Activity — no NavController).
 * Hosts the fullscreen Mapbox canvas, AGSL filter overlay, chrome layer,
 * and all four ModalBottomSheet panels. Sheet visibility is hoisted into
 * Boolean state here rather than pushed into a navigation graph.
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

    // One sheet open at a time — Boolean flags are mutually exclusive (P3-RISK-04)
    var showLandmarkPanel by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        // Map canvas wrapped in the active AGSL filter RenderEffect (ADR-003)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .applyFilterEffect(filterUiState.selectedFilter, filterViewModel)
        ) {
            MapboxMapContent(
                mapUiState = mapUiState,
                onMapReady = mapViewModel::onMapReady,
                onMapTap = mapViewModel::showChrome,
                onLandmarkSelected = mapViewModel::navigateToLandmark,
            )
        }

        // Chrome: FAB stack + FilterStrip (shown on map tap, hidden on tap-to-dismiss)
        AnimatedVisibility(
            visible = mapUiState.isChromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                FilterStrip(
                    filterViewModel = filterViewModel,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 80.dp),
                )
                MapFabStack(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp),
                    onBrowseLandmarks = { showLandmarkPanel = true },
                    onRandomLandmark = mapViewModel::randomLandmark,
                    onSaveWallpaper = mapViewModel::startSave,
                    onOpenSettings = { showSettings = true },
                )
            }
        }

        // Connectivity banner — always active, not chrome-gated (NFR-NET-01)
        ConnectivityOverlay(modifier = Modifier.align(Alignment.TopCenter))
    }

    // ModalBottomSheets rendered outside the Box so they float above all content
    if (showLandmarkPanel) {
        LandmarkPanelSheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                mapViewModel.navigateToLandmark(landmark)
                showLandmarkPanel = false
            },
            onDismiss = { showLandmarkPanel = false },
        )
    }
    if (showSearch) {
        SearchSheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                mapViewModel.navigateToLandmark(landmark)
                showSearch = false
            },
            onDismiss = { showSearch = false },
        )
    }
    if (showHistory) {
        HistorySheet(
            panelViewModel = landmarkPanelViewModel,
            onDismiss = { showHistory = false },
        )
    }
    if (showSettings) {
        SettingsSheet(
            settingsViewModel = settingsViewModel,
            onDismiss = { showSettings = false },
        )
    }
}

/**
 * Applies the AGSL RuntimeShader as a Compose RenderEffect wrapping the map canvas.
 * Returns an unmodified Modifier for ORIGINAL to avoid any GPU compositing overhead.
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
        }
    )
}
