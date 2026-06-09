package io.dev.mapaper.presentation.viewmodel

import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.model.HistoryEntryType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.usecase.history.ClearHistoryUseCase
import io.dev.mapaper.domain.usecase.history.GetHistoryUseCase
import io.dev.mapaper.domain.usecase.landmark.GetFeaturedLandmarksUseCase
import io.dev.mapaper.domain.usecase.landmark.GetLandmarksUseCase
import io.dev.mapaper.domain.usecase.landmark.SearchLandmarksUseCase
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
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
class LandmarkPanelViewModelTest {

    private val getLandmarksUseCase: GetLandmarksUseCase = mockk()
    private val getFeaturedLandmarksUseCase: GetFeaturedLandmarksUseCase = mockk()
    private val getHistoryUseCase: GetHistoryUseCase = mockk()
    private val searchLandmarksUseCase: SearchLandmarksUseCase = mockk()
    private val clearHistoryUseCase: ClearHistoryUseCase = mockk()

    private lateinit var viewModel: LandmarkPanelViewModel

    private val landmark1 = testLandmark("L1", featured = true)
    private val landmark2 = testLandmark("L2", featured = false)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { getLandmarksUseCase() } returns flowOf(listOf(landmark1, landmark2))
        every { getFeaturedLandmarksUseCase() } returns flowOf(listOf(landmark1))
        every { getHistoryUseCase() } returns flowOf(emptyList())
        viewModel = LandmarkPanelViewModel(
            getLandmarksUseCase,
            getFeaturedLandmarksUseCase,
            getHistoryUseCase,
            searchLandmarksUseCase,
            clearHistoryUseCase,
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init loads featured landmarks into panelState`() {
        assertEquals(listOf(landmark1), viewModel.panelState.value.featured)
    }

    @Test
    fun `init loads all landmarks into panelState`() {
        assertEquals(listOf(landmark1, landmark2), viewModel.panelState.value.allLandmarks)
    }

    @Test
    fun `init loads empty history into historyState`() {
        assertTrue(viewModel.historyState.value.entries.isEmpty())
        assertFalse(viewModel.historyState.value.isLoading)
    }

    @Test
    fun `init sets isLoading false after featured emit`() {
        assertFalse(viewModel.panelState.value.isLoading)
    }

    @Test
    fun `history entries from useCase appear in historyState`() {
        val entries = listOf(testHistoryEntry("L1"), testHistoryEntry("L2"))
        every { getHistoryUseCase() } returns flowOf(entries)

        val vm = LandmarkPanelViewModel(
            getLandmarksUseCase, getFeaturedLandmarksUseCase,
            getHistoryUseCase, searchLandmarksUseCase, clearHistoryUseCase,
        )

        assertEquals(entries, vm.historyState.value.entries)
    }

    @Test
    fun `onSearchQueryChanged empty string clears results`() {
        viewModel.onSearchQueryChanged("")
        assertTrue(viewModel.searchState.value.results.isEmpty())
        assertFalse(viewModel.searchState.value.isSearching)
    }

    @Test
    fun `onSearchQueryChanged non-empty query sets isSearching and dispatches search`() = runTest {
        every { searchLandmarksUseCase("berlin") } returns flowOf(listOf(landmark1))

        viewModel.onSearchQueryChanged("berlin")

        assertEquals(listOf(landmark1), viewModel.searchState.value.results)
        assertEquals("berlin", viewModel.searchState.value.query)
    }

    @Test
    fun `clearHistory delegates to ClearHistoryUseCase`() = runTest {
        coEvery { clearHistoryUseCase() } just runs

        viewModel.clearHistory()

        coVerify(exactly = 1) { clearHistoryUseCase() }
    }

    private fun testLandmark(id: String, featured: Boolean = false) = Landmark(
        id = id, nameEn = "Name $id", name = "Name $id",
        type = LandmarkType.country, country = "Germany", city = "Berlin",
        lat = 52.5, lng = 13.4, zoom = 15.0, pitch = 45.0, bearing = 0.0,
        cameraMode = CameraMode.outdoor, featured = featured, mapboxIconId = "",
    )

    private fun testHistoryEntry(landmarkId: String) = HistoryEntry(
        landmarkId = landmarkId,
        filterIndex = 0,
        timestamp = 1_000L,
        entryType = HistoryEntryType.VIEW,
    )
}
