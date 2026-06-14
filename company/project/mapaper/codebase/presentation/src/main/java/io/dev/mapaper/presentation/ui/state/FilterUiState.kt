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
// IDS v1.1 §S5-A07: positions 1–9 are high-contrast editorial styles;
// positions 10–14 are warm/colour-grading styles.
private fun canonicalFilterOrder(): List<FilterType> = listOf(
    FilterType.ORIGINAL,
    FilterType.DRAMA,
    FilterType.MONO,
    FilterType.NOIR,
    FilterType.SEPIA,
    FilterType.BLEACH_BYPASS,
    FilterType.COOL,
    FilterType.TILT_SHIFT,
    FilterType.VIGNETTE,
    FilterType.WARM,
    FilterType.CINEMATIC,
    FilterType.CROSS_PROCESS,
    FilterType.FADED,
    FilterType.VIVID,
)
