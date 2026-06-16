package io.dev.mapaper.domain.usecase.filter

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.repository.FilterRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetActiveFilterUseCaseTest {

    private val repository: FilterRepository = mockk(relaxed = true)
    private val useCase = GetActiveFilterUseCase(repository)

    @Test
    fun `invoke delegates to repository getActiveFilter`() {
        useCase()

        verify(exactly = 1) { repository.getActiveFilter() }
    }

    @Test
    fun `invoke returns active filter from repository`() = runTest {
        every { repository.getActiveFilter() } returns flowOf(FilterType.VIVID)

        val result = useCase().first()

        assertEquals(FilterType.VIVID, result)
    }
}
