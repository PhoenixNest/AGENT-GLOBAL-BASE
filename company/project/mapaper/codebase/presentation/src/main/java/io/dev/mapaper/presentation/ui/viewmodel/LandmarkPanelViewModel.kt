package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.usecase.history.ClearHistoryUseCase
import io.dev.mapaper.domain.usecase.history.GetHistoryUseCase
import io.dev.mapaper.domain.usecase.landmark.GetFeaturedLandmarksUseCase
import io.dev.mapaper.domain.usecase.landmark.GetLandmarksUseCase
import io.dev.mapaper.domain.usecase.landmark.SearchLandmarksUseCase
import io.dev.mapaper.presentation.ui.state.HistoryUiState
import io.dev.mapaper.presentation.ui.state.PanelUiState
import io.dev.mapaper.presentation.ui.state.SearchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives LandmarkPanelSheet (featured + full list), SearchSheet (debounced query),
 * and HistorySheet (view/clear history). All three exposing separate StateFlow streams
 * so composables subscribe only to the state they actually render.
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

    /**
     * Called by SearchSheet on every keystroke. The composable applies a 300 ms
     * LaunchedEffect debounce before invoking this function (P3-RISK-03 search latency).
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

    /** Delegates to ClearHistoryUseCase — HistoryRepositoryImpl purges the DataStore list. */
    fun clearHistory() {
        viewModelScope.launch { clearHistoryUseCase() }
    }
}
