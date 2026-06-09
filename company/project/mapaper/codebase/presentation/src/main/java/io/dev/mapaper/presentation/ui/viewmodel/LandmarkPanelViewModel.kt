package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.usecase.history.ClearHistoryUseCase
import io.dev.mapaper.domain.usecase.history.GetHistoryUseCase
import io.dev.mapaper.domain.usecase.landmark.GetFeaturedLandmarksUseCase
import io.dev.mapaper.domain.usecase.landmark.GetLandmarksUseCase
import io.dev.mapaper.domain.usecase.landmark.SearchLandmarksUseCase
import io.dev.mapaper.presentation.ui.state.HistoryEntryEnriched
import io.dev.mapaper.presentation.ui.state.HistoryUiState
import io.dev.mapaper.presentation.ui.state.PanelUiState
import io.dev.mapaper.presentation.ui.state.SearchUiState
import io.dev.mapaper.presentation.ui.state.displayLabel
import io.dev.mapaper.presentation.ui.state.lightPresetEmoji
import io.dev.mapaper.presentation.ui.state.relativeTimeFrom
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives LandmarkPanelSheet (featured + full list), SearchSheet (debounced query),
 * and HistorySheet (enriched history with landmark names + relative times).
 */
@HiltViewModel
class LandmarkPanelViewModel @Inject constructor(
    private val getLandmarksUseCase: GetLandmarksUseCase,
    private val getFeaturedLandmarksUseCase: GetFeaturedLandmarksUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val searchLandmarksUseCase: SearchLandmarksUseCase,
    private val clearHistoryUseCase: ClearHistoryUseCase,
) : ViewModel() {

    private val _panelState = MutableStateFlow(PanelUiState())
    val panelState: StateFlow<PanelUiState> = _panelState.asStateFlow()

    private val _historyState = MutableStateFlow(HistoryUiState())
    val historyState: StateFlow<HistoryUiState> = _historyState.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    init {
        loadLandmarks()
        collectHistory()
        collectEnrichedHistory()
    }

    private fun loadLandmarks() {
        viewModelScope.launch {
            launch {
                getFeaturedLandmarksUseCase().collect { featured ->
                    _panelState.update { it.copy(featured = featured, isLoading = false) }
                }
            }
            launch {
                getLandmarksUseCase().collect { all ->
                    _panelState.update { it.copy(allLandmarks = all) }
                }
            }
        }
    }

    private fun collectHistory() {
        viewModelScope.launch {
            getHistoryUseCase().collect { entries ->
                _historyState.update { it.copy(entries = entries, isLoading = false) }
            }
        }
    }

    /** Combines raw history with loaded landmarks to produce enriched display rows (IDS §5.5, PA-07). */
    private fun collectEnrichedHistory() {
        viewModelScope.launch {
            combine(_historyState, _panelState) { hist, panel ->
                val landmarkMap = panel.allLandmarks.associateBy { it.id }
                hist.entries.take(200).map { entry ->
                    val landmark = landmarkMap[entry.landmarkId]
                    val filterType = FilterType.values().getOrNull(entry.filterIndex) ?: FilterType.ORIGINAL
                    HistoryEntryEnriched(
                        entry = entry,
                        landmark = landmark,
                        landmarkName = landmark?.name ?: entry.landmarkId,
                        landmarkCity = landmark?.city ?: "",
                        landmarkCountry = landmark?.country ?: "",
                        filterLabel = filterType.displayLabel(),
                        lightPresetEmoji = entry.lightPresetEmoji(),
                        relativeTime = relativeTimeFrom(entry.timestamp),
                    )
                }
            }.collect { enriched ->
                _historyState.update { it.copy(enrichedEntries = enriched) }
            }
        }
    }

    /**
     * Called by SearchSheet on every keystroke — debounce is applied in the composable (150 ms).
     */
    fun onSearchQueryChanged(query: String) {
        _searchState.update { it.copy(query = query, isSearching = query.isNotEmpty()) }
        if (query.isEmpty()) {
            _searchState.update { it.copy(results = emptyList(), isSearching = false) }
            return
        }
        viewModelScope.launch {
            searchLandmarksUseCase(query).collect { results ->
                _searchState.update { it.copy(results = results, isSearching = false) }
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch { clearHistoryUseCase() }
    }
}
