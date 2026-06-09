package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.model.WallpaperTarget

/** Full settings sheet state (IDS §5.8, §10.1 — CDO-locked sections). */
data class SettingsUiState(
    // Map Display section
    val autoLightPreset: Boolean = true,
    val manualLightPreset: LightPreset = LightPreset.DAY,
    val show3dLandmarks: Boolean = true,
    val show3dBuildings: Boolean = true,
    val autoHideControls: Boolean = true,

    // Map Labels section
    val showPlaceLabels: Boolean = true,
    val showRoadLabels: Boolean = true,
    val showPoiLabels: Boolean = true,
    val showTransitLabels: Boolean = true,

    // Privacy section
    val telemetryEnabled: Boolean = true,

    // Phase 4 — wallpaper set destination
    val wallpaperTarget: WallpaperTarget = WallpaperTarget.HOME,
)
