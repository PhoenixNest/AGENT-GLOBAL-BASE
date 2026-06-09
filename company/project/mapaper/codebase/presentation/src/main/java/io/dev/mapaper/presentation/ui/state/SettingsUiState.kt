package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.WallpaperTarget

/** Settings sheet state — telemetry consent flag and wallpaper set destination. */
data class SettingsUiState(
    val telemetryEnabled: Boolean = true,
    val wallpaperTarget: WallpaperTarget = WallpaperTarget.HOME,
)
