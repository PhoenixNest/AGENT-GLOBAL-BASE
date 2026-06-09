package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.Landmark

/** SearchSheet state — current query text, debounced results list, and in-progress flag. */
data class SearchUiState(
    val query: String = "",
    val results: List<Landmark> = emptyList(),
    val isSearching: Boolean = false,
)
