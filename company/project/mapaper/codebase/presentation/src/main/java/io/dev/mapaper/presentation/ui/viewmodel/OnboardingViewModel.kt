package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.usecase.landmark.GetOnboardingLandmarksUseCase
import io.dev.mapaper.domain.usecase.settings.SetOnboardingCompletedUseCase
import io.dev.mapaper.presentation.ui.state.OnboardingUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for OnboardingActivity — drives the three-screen flow (Welcome → Features →
 * Pick a Landmark) and writes the DataStore completion flag on finish.
 *
 * The Mapbox SDK is not initialized during onboarding; the pick-a-landmark grid is sourced
 * from the bundled landmarks.json, so it is available with no network or map initialization.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val getOnboardingLandmarksUseCase: GetOnboardingLandmarksUseCase,
    private val setOnboardingCompletedUseCase: SetOnboardingCompletedUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        // Resolve the curated onboarding landmarks up front so the grid is ready the moment
        // the user reaches Screen 3.
        viewModelScope.launch {
            val landmarks = getOnboardingLandmarksUseCase()
            _uiState.update { it.copy(heroLandmarks = landmarks, isLoading = false) }
        }
    }

    /** Marks the given [landmarkId] as the user's chosen first landmark. */
    fun selectLandmark(landmarkId: String) {
        _uiState.update { it.copy(selectedLandmarkId = landmarkId) }
    }

    /** Advances to the next onboarding screen. */
    fun nextPage() {
        _uiState.update { it.copy(currentPage = it.currentPage + 1) }
    }

    /** Returns to the previous onboarding screen; no-ops at page 0. */
    fun previousPage() {
        _uiState.update { it.copy(currentPage = (it.currentPage - 1).coerceAtLeast(0)) }
    }

    /**
     * Writes the onboarding-completed flag to DataStore and invokes [onFinish] with the chosen
     * landmark id. Selection is mandatory on the pick screen, so the id is normally non-null;
     * it can still be null only via the page-overflow safety path. Clearing the back stack and
     * launching MainActivity is the caller's responsibility.
     */
    fun completeOnboarding(onFinish: (String?) -> Unit) {
        viewModelScope.launch {
            setOnboardingCompletedUseCase(true)
            onFinish(_uiState.value.selectedLandmarkId)
        }
    }
}
