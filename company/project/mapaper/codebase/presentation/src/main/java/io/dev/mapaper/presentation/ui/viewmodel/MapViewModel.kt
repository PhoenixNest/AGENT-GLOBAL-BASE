package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.model.HistoryEntryType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.usecase.filter.GetActiveFilterUseCase
import io.dev.mapaper.domain.usecase.history.AddHistoryEntryUseCase
import io.dev.mapaper.domain.usecase.landmark.GetRandomLandmarkUseCase
import io.dev.mapaper.domain.usecase.lightpreset.ScheduleLightPresetPollingUseCase
import io.dev.mapaper.presentation.ui.state.MapUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Orchestrates map canvas state: current landmark, active filter, time-of-day light preset,
 * chrome visibility, and wallpaper save initiation. All business logic runs through domain UseCases.
 */
@HiltViewModel
class MapViewModel @Inject constructor(
    private val getRandomLandmarkUseCase: GetRandomLandmarkUseCase,
    private val getActiveFilterUseCase: GetActiveFilterUseCase,
    private val scheduleLightPresetPollingUseCase: ScheduleLightPresetPollingUseCase,
    private val addHistoryEntryUseCase: AddHistoryEntryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        collectActiveFilter()
        collectLightPreset()
    }

    private fun collectActiveFilter() {
        viewModelScope.launch {
            getActiveFilterUseCase().collect { filter ->
                _uiState.update { it.copy(selectedFilter = filter) }
            }
        }
    }

    /** Starts the 60-second polling loop defined in ScheduleLightPresetPollingUseCase. */
    private fun collectLightPreset() {
        viewModelScope.launch {
            scheduleLightPresetPollingUseCase().collect { preset ->
                _uiState.update { it.copy(lightPreset = preset) }
            }
        }
    }

    /** Navigates the map to the given landmark and records a VIEW history entry. */
    fun navigateToLandmark(landmark: Landmark) {
        _uiState.update { it.copy(currentLandmark = landmark, isLoading = false) }
        viewModelScope.launch {
            addHistoryEntryUseCase(
                HistoryEntry(
                    landmarkId = landmark.id,
                    filterIndex = _uiState.value.selectedFilter.ordinal,
                    timestamp = System.currentTimeMillis(),
                    entryType = HistoryEntryType.VIEW,
                )
            )
        }
    }

    /** Picks a random landmark using the sliding-window no-repeat strategy (GetRandomLandmarkUseCase). */
    fun randomLandmark() {
        viewModelScope.launch {
            val landmark = getRandomLandmarkUseCase()
            if (landmark != null) navigateToLandmark(landmark)
        }
    }

    /** Toggles chrome (FAB stack + FilterStrip) visibility on map long-press. */
    fun toggleChrome() {
        _uiState.update { it.copy(isChromeVisible = !it.isChromeVisible) }
    }

    /** Makes chrome visible on single map tap. */
    fun showChrome() {
        _uiState.update { it.copy(isChromeVisible = true) }
    }

    /**
     * Begins the wallpaper save+set flow — isSaving = true triggers PreviewCropScreen in Phase 4.
     * Phase 3 does not implement the crop or set steps; those belong to Phase 4.
     */
    fun startSave() {
        _uiState.update { it.copy(isSaving = true) }
    }

    /** Cancels the in-progress save+set flow. */
    fun cancelSave() {
        _uiState.update { it.copy(isSaving = false) }
    }

    /** Signals that the MapboxMap surface is ready and initial loading is complete. */
    fun onMapReady() {
        _uiState.update { it.copy(isLoading = false) }
    }
}
