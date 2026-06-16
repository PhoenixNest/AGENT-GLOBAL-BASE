package io.dev.mapaper.presentation.viewmodel

import io.dev.mapaper.domain.usecase.landmark.GetOnboardingLandmarksUseCase
import io.dev.mapaper.domain.usecase.settings.SetOnboardingCompletedUseCase
import io.dev.mapaper.presentation.ui.viewmodel.OnboardingViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val getOnboardingLandmarksUseCase = mockk<GetOnboardingLandmarksUseCase>()
    private val setOnboardingCompletedUseCase = mockk<SetOnboardingCompletedUseCase>(relaxed = true)
    private lateinit var viewModel: OnboardingViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { getOnboardingLandmarksUseCase() } returns emptyList()
        viewModel = OnboardingViewModel(getOnboardingLandmarksUseCase, setOnboardingCompletedUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has currentPage 0`() {
        assertEquals(0, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `nextPage increments currentPage to 1`() {
        viewModel.nextPage()
        assertEquals(1, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `previousPage at page 0 stays at 0`() {
        viewModel.previousPage()
        assertEquals(0, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `selectLandmark records selected landmark id in state`() {
        viewModel.selectLandmark("CL-085")
        assertEquals("CL-085", viewModel.uiState.value.selectedLandmarkId)
    }

    @Test
    fun `completeOnboarding calls setOnboardingCompletedUseCase with true`() {
        viewModel.completeOnboarding { }
        coVerify(exactly = 1) { setOnboardingCompletedUseCase(true) }
    }
}
