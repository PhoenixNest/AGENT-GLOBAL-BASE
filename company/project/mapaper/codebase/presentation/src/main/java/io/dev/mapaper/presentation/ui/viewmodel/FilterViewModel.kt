package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.data.filter.FilterShaderCache
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.usecase.filter.GetActiveFilterUseCase
import io.dev.mapaper.domain.usecase.filter.SetActiveFilterUseCase
import io.dev.mapaper.presentation.ui.state.FilterUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the FilterStrip and provides the AGSL shader map to MapScreen for RenderEffect application.
 *
 * FilterShaderCache is injected from :data because RuntimeShader is an Android API and
 * cannot live in the zero-Android :domain module.
 */
@HiltViewModel
class FilterViewModel @Inject constructor(
    private val getActiveFilterUseCase: GetActiveFilterUseCase,
    private val setActiveFilterUseCase: SetActiveFilterUseCase,
    private val shaderCache: FilterShaderCache,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState: StateFlow<FilterUiState> = _uiState.asStateFlow()

    /**
     * Exposes the compiled shader map so MapScreen can build a RenderEffect from the
     * active FilterType without an additional repository round-trip.
     * The map is lazily compiled on first access.
     */
    val shaders get() = shaderCache.shaders

    init {
        // ARCH-P2-001: pre-compile all 14 AGSL shaders on a background thread so the first
        // filter-chip tap is stutter-free (no compile stall on the rendering thread).
        viewModelScope.launch(Dispatchers.Default) { shaderCache.shaders }
        viewModelScope.launch {
            getActiveFilterUseCase().collect { filter ->
                _uiState.update { it.copy(selectedFilter = filter) }
            }
        }
    }

    /** Persists the selected filter via SetActiveFilterUseCase → FilterRepositoryImpl → DataStore. */
    fun selectFilter(filter: FilterType) {
        viewModelScope.launch { setActiveFilterUseCase(filter) }
    }
}
