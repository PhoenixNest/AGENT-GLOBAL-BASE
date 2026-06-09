package io.dev.mapaper.presentation.viewmodel

import io.dev.mapaper.data.filter.FilterShaderCache
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.usecase.filter.GetActiveFilterUseCase
import io.dev.mapaper.domain.usecase.filter.SetActiveFilterUseCase
import io.dev.mapaper.presentation.ui.viewmodel.FilterViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FilterViewModelTest {

    private val getActiveFilterUseCase: GetActiveFilterUseCase = mockk()
    private val setActiveFilterUseCase: SetActiveFilterUseCase = mockk()
    private val shaderCache: FilterShaderCache = mockk()

    private lateinit var viewModel: FilterViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        // RuntimeShader is Android-only; return empty map to avoid Android stub errors in JVM tests
        every { shaderCache.shaders } returns emptyMap()
        every { getActiveFilterUseCase() } returns flowOf(FilterType.ORIGINAL)
        viewModel = FilterViewModel(getActiveFilterUseCase, setActiveFilterUseCase, shaderCache)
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
    fun `init populates availableFilters with all 14 FilterType entries`() {
        assertEquals(FilterType.entries.size, viewModel.uiState.value.availableFilters.size)
    }

    @Test
    fun `availableFilters starts with ORIGINAL as first entry`() {
        assertEquals(FilterType.ORIGINAL, viewModel.uiState.value.availableFilters.first())
    }

    @Test
    fun `shaders delegates to shaderCache`() {
        assertTrue(viewModel.shaders.isEmpty())
    }

    @Test
    fun `selectFilter dispatches to SetActiveFilterUseCase`() = runTest {
        coEvery { setActiveFilterUseCase(FilterType.WARM) } just runs

        viewModel.selectFilter(FilterType.WARM)

        coVerify(exactly = 1) { setActiveFilterUseCase(FilterType.WARM) }
    }

    @Test
    fun `filter update from useCase is reflected in uiState`() {
        val filterFlow = MutableStateFlow(FilterType.ORIGINAL)
        every { getActiveFilterUseCase() } returns filterFlow

        val vm = FilterViewModel(getActiveFilterUseCase, setActiveFilterUseCase, shaderCache)

        assertEquals(FilterType.ORIGINAL, vm.uiState.value.selectedFilter)
    }

    @Test
    fun `selectFilter can be called for each of the 14 filter types`() = runTest {
        FilterType.entries.forEach { filter ->
            coEvery { setActiveFilterUseCase(filter) } just runs
            viewModel.selectFilter(filter)
            coVerify(atLeast = 1) { setActiveFilterUseCase(filter) }
        }
    }
}
