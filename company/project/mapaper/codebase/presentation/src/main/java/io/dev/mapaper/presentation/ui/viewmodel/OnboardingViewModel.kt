package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.usecase.landmark.GetFeaturedLandmarksUseCase
import io.dev.mapaper.domain.usecase.settings.SetOnboardingCompletedUseCase
import io.dev.mapaper.presentation.ui.state.OnboardingUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for OnboardingActivity — drives the three-screen flow (Welcome → Features →
 * Pick a Landmark) and writes the DataStore completion flag on finish.
 *
 * The Mapbox SDK is NOT initialized during onboarding (PRD CTO-06). Featured landmark data
 * is sourced from the bundled assets/landmarks.json via LandmarkJsonDataSource, so it is
 * available without a network connection or map initialization.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val getFeaturedLandmarksUseCase: GetFeaturedLandmarksUseCase,
    private val setOnboardingCompletedUseCase: SetOnboardingCompletedUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        // Collect the first emission from the featured landmarks flow so the pick-a-landmark
        // grid is populated immediately when the user reaches Screen 3 (L4 — RAG retrieval
        // pattern: featured = true acts as the query predicate; landmark JSON is the index).
        viewModelScope.launch {
            val landmarks = getFeaturedLandmarksUseCase().first()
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
     * Writes `onboarding_completed = true` to DataStore and invokes [onFinish] with the
     * selected landmark id (null if user skipped selection). Clearing the back stack and
     * launching MainActivity is the caller's responsibility.
     */
    fun completeOnboarding(onFinish: (String?) -> Unit) {
        viewModelScope.launch {
            setOnboardingCompletedUseCase(true)
            onFinish(_uiState.value.selectedLandmarkId)
        }
    }
}
