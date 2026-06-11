package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.FilterType

/** Filter reel state — canonical strip order plus the currently active chip. */
data class FilterUiState(
    val selectedFilter: FilterType = FilterType.ORIGINAL,
    val availableFilters: List<FilterType> = canonicalFilterOrder(),
)

/**
 * Returns the 14 filters in the canonical strip order.
 * This order is locked for MAPAPER v1.0.
 */
private fun canonicalFilterOrder(): List<FilterType> = listOf(
    FilterType.ORIGINAL,
    FilterType.WARM,
    FilterType.CINEMATIC,
    FilterType.CROSS_PROCESS,
    FilterType.FADED,
    FilterType.VIVID,
    FilterType.DRAMA,
    FilterType.MONO,
    FilterType.NOIR,
    FilterType.SEPIA,
    FilterType.BLEACH_BYPASS,
    FilterType.COOL,
    FilterType.TILT_SHIFT,
    FilterType.VIGNETTE,
)
