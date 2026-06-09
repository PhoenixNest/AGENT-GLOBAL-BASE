package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.HistoryEntry

/** HistorySheet state — up to 200 FIFO entries, enforced at HistoryRepositoryImpl (NFR-DATA-01). */
data class HistoryUiState(
    val entries: List<HistoryEntry> = emptyList(),
    val isLoading: Boolean = true,
)
