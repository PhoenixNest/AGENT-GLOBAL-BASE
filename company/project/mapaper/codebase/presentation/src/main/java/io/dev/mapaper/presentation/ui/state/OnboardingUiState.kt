package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.Landmark

data class OnboardingUiState(
    val currentPage: Int = 0,
    val heroLandmarks: List<Landmark> = emptyList(),
    val selectedLandmarkId: String? = null,
    val isLoading: Boolean = true,
)
