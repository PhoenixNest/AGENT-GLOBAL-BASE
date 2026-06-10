package io.dev.mapaper.presentation.ui.screen.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.presentation.ui.viewmodel.OnboardingViewModel

/**
 * Root composable for OnboardingActivity. Routes to the correct screen based on
 * [OnboardingUiState.currentPage]:
 *   0 → WelcomeScreen
 *   1 → FeaturesScreen
 *   2 → PickLandmarkScreen
 *   else → completeOnboarding (safety guard — should not be reached in normal flow)
 *
 * Navigation callbacks are passed from the ViewModel so each screen remains stateless.
 */
@Composable
fun OnboardingHost(
    onFinish: (String?) -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (uiState.currentPage) {
        0 -> WelcomeScreen(
            onGetStarted = viewModel::nextPage,
            onSkip = viewModel::nextPage,
        )
        1 -> FeaturesScreen(
            onChooseLandmark = viewModel::nextPage,
            onBack = viewModel::previousPage,
            onSkip = viewModel::nextPage,
        )
        2 -> PickLandmarkScreen(
            heroLandmarks = uiState.heroLandmarks,
            selectedLandmarkId = uiState.selectedLandmarkId,
            isLoading = uiState.isLoading,
            onTileTap = viewModel::selectLandmark,
            onStartExploring = { viewModel.completeOnboarding(onFinish) },
            onBack = viewModel::previousPage,
        )
        // Safety fallback — completes onboarding if page counter overflows
        else -> viewModel.completeOnboarding(onFinish)
    }
}
