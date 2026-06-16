package io.dev.mapaper.presentation.viewmodel

import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.usecase.filter.GetActiveFilterUseCase
import io.dev.mapaper.domain.usecase.history.AddHistoryEntryUseCase
import io.dev.mapaper.domain.usecase.landmark.GetLandmarkByIdUseCase
import io.dev.mapaper.domain.usecase.landmark.GetRandomLandmarkUseCase
import io.dev.mapaper.domain.usecase.lightpreset.ScheduleLightPresetPollingUseCase
import io.dev.mapaper.domain.usecase.settings.IsTutorialSeenUseCase
import io.dev.mapaper.domain.usecase.settings.SetTutorialSeenUseCase
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.presentation.ui.viewmodel.MapViewModel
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
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {

    private val getRandomLandmarkUseCase: GetRandomLandmarkUseCase = mockk()
    private val getLandmarkByIdUseCase: GetLandmarkByIdUseCase = mockk()
    private val getActiveFilterUseCase: GetActiveFilterUseCase = mockk()
    private val scheduleLightPresetPollingUseCase: ScheduleLightPresetPollingUseCase = mockk()
    private val addHistoryEntryUseCase: AddHistoryEntryUseCase = mockk()
    private val settingsRepository: SettingsRepository = mockk()
    private val isTutorialSeenUseCase: IsTutorialSeenUseCase = mockk()
    private val setTutorialSeenUseCase: SetTutorialSeenUseCase = mockk()

    private lateinit var viewModel: MapViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { getActiveFilterUseCase() } returns flowOf(FilterType.ORIGINAL)
        every { scheduleLightPresetPollingUseCase() } returns flowOf(LightPreset.DAY)
        // Auto preset enabled → light preset is sourced from the polling use case (DAY).
        every { settingsRepository.isAutoLightPresetEnabled() } returns flowOf(true)
        every { settingsRepository.getManualLightPreset() } returns flowOf(LightPreset.DAY)
        // Tutorial already seen → scheduleTutorialAutoShow() exits immediately without delay.
        every { isTutorialSeenUseCase() } returns flowOf(true)
        // Last-viewed-landmark persistence is fire-and-forget; restore reads null by default.
        coEvery { settingsRepository.setLastLandmarkId(any()) } just runs
        every { settingsRepository.getLastLandmarkId() } returns flowOf(null)
        viewModel = MapViewModel(
            getRandomLandmarkUseCase,
            getLandmarkByIdUseCase,
            getActiveFilterUseCase,
            scheduleLightPresetPollingUseCase,
            addHistoryEntryUseCase,
            settingsRepository,
            isTutorialSeenUseCase,
            setTutorialSeenUseCase,
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init collects active filter into uiState`() {
        assertEquals(FilterType.ORIGINAL, viewModel.uiState.value.selectedFilter)
    }

    @Test
    fun `init collects light preset into uiState`() {
        assertEquals(LightPreset.DAY, viewModel.uiState.value.lightPreset)
    }

    @Test
    fun `navigateToLandmark updates currentLandmark and records history`() = runTest {
        coEvery { addHistoryEntryUseCase(any()) } just runs
        val landmark = testLandmark("L1")

        viewModel.navigateToLandmark(landmark)

        assertEquals(landmark, viewModel.uiState.value.currentLandmark)
        assertFalse(viewModel.uiState.value.isLoading)
        coVerify(exactly = 1) { addHistoryEntryUseCase(any<HistoryEntry>()) }
    }

    @Test
    fun `navigateToLandmark persists the landmark as last viewed`() = runTest {
        coEvery { addHistoryEntryUseCase(any()) } just runs

        viewModel.navigateToLandmark(testLandmark("L7"))

        coVerify(exactly = 1) { settingsRepository.setLastLandmarkId("L7") }
    }

    @Test
    fun `loadInitialLandmark uses explicit id and records a view`() = runTest {
        coEvery { addHistoryEntryUseCase(any()) } just runs
        coEvery { getLandmarkByIdUseCase("L5") } returns testLandmark("L5")

        viewModel.loadInitialLandmark("L5")

        assertEquals("L5", viewModel.uiState.value.currentLandmark?.id)
        coVerify(exactly = 1) { addHistoryEntryUseCase(any<HistoryEntry>()) }
    }

    @Test
    fun `loadInitialLandmark restores stored landmark without recording history`() = runTest {
        every { settingsRepository.getLastLandmarkId() } returns flowOf("L9")
        coEvery { getLandmarkByIdUseCase("L9") } returns testLandmark("L9")

        viewModel.loadInitialLandmark(null)

        assertEquals("L9", viewModel.uiState.value.currentLandmark?.id)
        coVerify(exactly = 0) { addHistoryEntryUseCase(any<HistoryEntry>()) }
    }

    @Test
    fun `loadInitialLandmark falls back to random landmark when no stored id`() = runTest {
        // setUp() already stubs getLastLandmarkId() → flowOf(null), so branch 3 is exercised.
        coEvery { addHistoryEntryUseCase(any()) } just runs
        coEvery { getRandomLandmarkUseCase() } returns testLandmark("L99")

        viewModel.loadInitialLandmark(null)

        assertEquals("L99", viewModel.uiState.value.currentLandmark?.id)
        coVerify(exactly = 1) { getRandomLandmarkUseCase() }
    }

    @Test
    fun `randomLandmark navigates when useCase returns a landmark`() = runTest {
        coEvery { addHistoryEntryUseCase(any()) } just runs
        coEvery { getRandomLandmarkUseCase() } returns testLandmark("L2")

        viewModel.randomLandmark()

        assertNotNull(viewModel.uiState.value.currentLandmark)
        assertEquals("L2", viewModel.uiState.value.currentLandmark?.id)
    }

    @Test
    fun `randomLandmark does not update state when useCase returns null`() = runTest {
        coEvery { getRandomLandmarkUseCase() } returns null

        viewModel.randomLandmark()

        assertNull(viewModel.uiState.value.currentLandmark)
    }

    @Test
    fun `toggleChrome flips isChromeVisible from false to true`() {
        assertFalse(viewModel.uiState.value.isChromeVisible)
        viewModel.toggleChrome()
        assertTrue(viewModel.uiState.value.isChromeVisible)
    }

    @Test
    fun `toggleChrome flips isChromeVisible from true back to false`() {
        viewModel.toggleChrome()
        viewModel.toggleChrome()
        assertFalse(viewModel.uiState.value.isChromeVisible)
    }

    @Test
    fun `showChrome sets isChromeVisible to true`() {
        viewModel.showChrome()
        assertTrue(viewModel.uiState.value.isChromeVisible)
    }

    @Test
    fun `startSave sets isSaving to true`() {
        viewModel.startSave()
        assertTrue(viewModel.uiState.value.isSaving)
    }

    @Test
    fun `cancelSave sets isSaving to false after startSave`() {
        viewModel.startSave()
        viewModel.cancelSave()
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    fun `onMapReady sets isLoading to false`() {
        viewModel.onMapReady()
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `dismissTutorial sets tutorialState isVisible to false`() = runTest {
        coEvery { setTutorialSeenUseCase(any()) } just runs
        // Flip visible first so there is a meaningful state change to assert against.
        viewModel.replayTutorial()
        assertTrue(viewModel.tutorialState.value.isVisible)
        viewModel.dismissTutorial()
        assertFalse(viewModel.tutorialState.value.isVisible)
    }

    @Test
    fun `dismissTutorial calls setTutorialSeenUseCase with true`() = runTest {
        coEvery { setTutorialSeenUseCase(any()) } just runs
        viewModel.dismissTutorial()
        coVerify(exactly = 1) { setTutorialSeenUseCase(true) }
    }

    @Test
    fun `replayTutorial sets tutorialState isVisible to true and resets step to 0`() {
        viewModel.replayTutorial()
        assertTrue(viewModel.tutorialState.value.isVisible)
        assertEquals(0, viewModel.tutorialState.value.currentStep)
    }

    private fun testLandmark(id: String) = Landmark(
        id = id, nameEn = "Name $id", name = "Name $id",
        type = LandmarkType.country, country = "Germany", city = "Berlin",
        lat = 52.5, lng = 13.4, zoom = 15.0, pitch = 45.0, bearing = 0.0,
        cameraMode = CameraMode.outdoor, featured = false, mapboxIconId = "",
    )
}
