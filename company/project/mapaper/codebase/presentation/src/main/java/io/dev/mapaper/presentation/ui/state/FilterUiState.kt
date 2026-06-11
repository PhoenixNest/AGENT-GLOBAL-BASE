package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.FilterType

/** Filter reel state — CDO-locked canonical strip order plus the currently active chip. */
data class FilterUiState(
    val selectedFilter: FilterType = FilterType.ORIGINAL,
    val availableFilters: List<FilterType> = canonicalFilterOrder(),
)

/**
 * Returns the 14 filters in the CDO-approved canonical strip order (Filter Style Guide v1.1).
 * This order is locked for MAPAPER v1.0 — changes require CDO written approval before Stage 6.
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
