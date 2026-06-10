package io.dev.mapaper.presentation.viewmodel

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.domain.usecase.wallpaper.GetTelemetryConsentUseCase
import io.dev.mapaper.domain.usecase.wallpaper.SetTelemetryConsentUseCase
import io.dev.mapaper.presentation.ui.viewmodel.SettingsViewModel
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
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val getTelemetryConsentUseCase: GetTelemetryConsentUseCase = mockk()
    private val setTelemetryConsentUseCase: SetTelemetryConsentUseCase = mockk()
    private val settingsRepository: SettingsRepository = mockk()

    private lateinit var viewModel: SettingsViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { getTelemetryConsentUseCase() } returns flowOf(true)
        every { settingsRepository.getWallpaperTarget() } returns flowOf(WallpaperTarget.HOME)
        // Stub the remaining IDS §5.8 settings flows collected in SettingsViewModel.init
        every { settingsRepository.isAutoLightPresetEnabled() } returns flowOf(true)
        every { settingsRepository.getManualLightPreset() } returns flowOf(LightPreset.DAY)
        every { settingsRepository.isShow3dLandmarksEnabled() } returns flowOf(true)
        every { settingsRepository.isShow3dBuildingsEnabled() } returns flowOf(true)
        every { settingsRepository.isAutoHideControlsEnabled() } returns flowOf(true)
        every { settingsRepository.isShowPlaceLabelsEnabled() } returns flowOf(true)
        every { settingsRepository.isShowRoadLabelsEnabled() } returns flowOf(true)
        every { settingsRepository.isShowPoiLabelsEnabled() } returns flowOf(false)
        every { settingsRepository.isShowTransitLabelsEnabled() } returns flowOf(false)
        viewModel = SettingsViewModel(getTelemetryConsentUseCase, setTelemetryConsentUseCase, settingsRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init collects telemetry consent into uiState`() {
        assertTrue(viewModel.uiState.value.telemetryEnabled)
    }

    @Test
    fun `init collects wallpaper target into uiState`() {
        assertEquals(WallpaperTarget.HOME, viewModel.uiState.value.wallpaperTarget)
    }

    @Test
    fun `telemetryEnabled false is reflected from useCase`() {
        every { getTelemetryConsentUseCase() } returns flowOf(false)

        val vm = SettingsViewModel(getTelemetryConsentUseCase, setTelemetryConsentUseCase, settingsRepository)

        assertFalse(vm.uiState.value.telemetryEnabled)
    }

    @Test
    fun `setTelemetryEnabled true dispatches to SetTelemetryConsentUseCase`() = runTest {
        coEvery { setTelemetryConsentUseCase(true) } just runs

        viewModel.setTelemetryEnabled(true)

        coVerify(exactly = 1) { setTelemetryConsentUseCase(true) }
    }

    @Test
    fun `setTelemetryEnabled false dispatches to SetTelemetryConsentUseCase`() = runTest {
        coEvery { setTelemetryConsentUseCase(false) } just runs

        viewModel.setTelemetryEnabled(false)

        coVerify(exactly = 1) { setTelemetryConsentUseCase(false) }
    }

    @Test
    fun `setWallpaperTarget HOME delegates to settingsRepository`() = runTest {
        coEvery { settingsRepository.setWallpaperTarget(WallpaperTarget.HOME) } just runs

        viewModel.setWallpaperTarget(WallpaperTarget.HOME)

        coVerify(exactly = 1) { settingsRepository.setWallpaperTarget(WallpaperTarget.HOME) }
    }

    @Test
    fun `setWallpaperTarget LOCK delegates to settingsRepository`() = runTest {
        coEvery { settingsRepository.setWallpaperTarget(WallpaperTarget.LOCK) } just runs

        viewModel.setWallpaperTarget(WallpaperTarget.LOCK)

        coVerify(exactly = 1) { settingsRepository.setWallpaperTarget(WallpaperTarget.LOCK) }
    }

    @Test
    fun `setWallpaperTarget BOTH delegates to settingsRepository`() = runTest {
        coEvery { settingsRepository.setWallpaperTarget(WallpaperTarget.BOTH) } just runs

        viewModel.setWallpaperTarget(WallpaperTarget.BOTH)

        coVerify(exactly = 1) { settingsRepository.setWallpaperTarget(WallpaperTarget.BOTH) }
    }
}
