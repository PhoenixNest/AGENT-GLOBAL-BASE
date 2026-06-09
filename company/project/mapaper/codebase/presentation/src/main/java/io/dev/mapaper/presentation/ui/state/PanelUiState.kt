package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.Landmark

/** State for the landmark browser panel — featured strip and full list. */
data class PanelUiState(
    val featured: List<Landmark> = emptyList(),
    val allLandmarks: List<Landmark> = emptyList(),
    val isLoading: Boolean = true,
)
