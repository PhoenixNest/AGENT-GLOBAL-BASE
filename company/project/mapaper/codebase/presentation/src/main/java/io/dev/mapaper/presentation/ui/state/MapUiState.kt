package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LightPreset

/** Immutable snapshot of the map canvas — emitted by MapViewModel on every state change. */
data class MapUiState(
    val currentLandmark: Landmark? = null,
    val lightPreset: LightPreset = LightPreset.DAY,
    val selectedFilter: FilterType = FilterType.ORIGINAL,
    val isChromeVisible: Boolean = false,
    val isSaving: Boolean = false,
    val isLoading: Boolean = true,
)

/** Emoji representation of a light preset for the NowPill ambient display. */
fun LightPreset.toEmoji(): String = when (this) {
    LightPreset.DAWN  -> "🌅"
    LightPreset.DAY   -> "☀️"
    LightPreset.DUSK  -> "🌆"
    LightPreset.NIGHT -> "🌙"
}
