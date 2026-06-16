package io.dev.mapaper.presentation.viewmodel

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.domain.usecase.wallpaper.SaveWallpaperUseCase
import io.dev.mapaper.domain.usecase.wallpaper.SetWallpaperUseCase
import io.dev.mapaper.presentation.ui.state.SaveUiState
import io.dev.mapaper.presentation.ui.viewmodel.SaveViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SaveViewModelTest {

    private val saveWallpaperUseCase = mockk<SaveWallpaperUseCase>(relaxed = true)
    private val setWallpaperUseCase = mockk<SetWallpaperUseCase>(relaxed = true)
    private val settingsRepository = mockk<SettingsRepository>()
    private lateinit var viewModel: SaveViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        coEvery { settingsRepository.setWallpaperTarget(any()) } just runs
        every { settingsRepository.getWallpaperTarget() } returns flowOf(WallpaperTarget.BOTH)
        viewModel = SaveViewModel(saveWallpaperUseCase, setWallpaperUseCase, settingsRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cancelSave resets uiState to default SaveUiState`() {
        viewModel.cancelSave()
        assertEquals(SaveUiState(), viewModel.uiState.value)
    }

    @Test
    fun `clearResult when no result set stays null`() {
        viewModel.clearResult()
        assertNull(viewModel.uiState.value.saveResult)
    }

    @Test
    fun `setWallpaperTarget HOME updates wallpaperTarget in uiState`() {
        viewModel.setWallpaperTarget(WallpaperTarget.HOME)
        assertEquals(WallpaperTarget.HOME, viewModel.uiState.value.wallpaperTarget)
    }

    @Test
    fun `setWallpaperTarget calls settingsRepository setWallpaperTarget`() {
        viewModel.setWallpaperTarget(WallpaperTarget.HOME)
        coVerify(exactly = 1) { settingsRepository.setWallpaperTarget(WallpaperTarget.HOME) }
    }

    @Test
    fun `confirmSave does not trigger save use case when capturedBitmap is null`() {
        val landmark = testLandmark("L1")
        viewModel.confirmSave(landmark, FilterType.ORIGINAL)
        coVerify { saveWallpaperUseCase(any(), any(), any()) wasNot io.mockk.Called }
    }

    @Test
    fun `saveToGalleryOnly does not trigger save use case when capturedBitmap is null`() {
        val landmark = testLandmark("L1")
        viewModel.saveToGalleryOnly(landmark, FilterType.ORIGINAL)
        coVerify { saveWallpaperUseCase(any(), any(), any()) wasNot io.mockk.Called }
    }

    private fun testLandmark(id: String) = io.dev.mapaper.domain.model.Landmark(
        id = id, nameEn = "Name $id", name = "Name $id",
        type = io.dev.mapaper.domain.model.LandmarkType.country, country = "Germany", city = "Berlin",
        lat = 52.5, lng = 13.4, zoom = 15.0, pitch = 45.0, bearing = 0.0,
        cameraMode = io.dev.mapaper.domain.model.CameraMode.outdoor, featured = false, mapboxIconId = "",
    )
}
