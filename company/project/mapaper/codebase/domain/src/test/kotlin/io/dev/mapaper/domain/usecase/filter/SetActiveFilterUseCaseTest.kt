package io.dev.mapaper.domain.usecase.filter

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.repository.FilterRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class SetActiveFilterUseCaseTest {

    private val repository: FilterRepository = mockk(relaxed = true)
    private val useCase = SetActiveFilterUseCase(repository)

    @Test
    fun `invoke delegates filter to repository setActiveFilter`() = runTest {
        useCase(FilterType.MONO)

        coVerify(exactly = 1) { repository.setActiveFilter(FilterType.MONO) }
    }

    @Test
    fun `invoke passes correct filter type to repository`() = runTest {
        useCase(FilterType.CINEMATIC)

        coVerify(exactly = 1) { repository.setActiveFilter(FilterType.CINEMATIC) }
    }
}
