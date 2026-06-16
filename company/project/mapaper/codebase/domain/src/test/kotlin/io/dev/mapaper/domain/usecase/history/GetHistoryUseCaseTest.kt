package io.dev.mapaper.domain.usecase.history

import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.model.HistoryEntryType
import io.dev.mapaper.domain.repository.HistoryRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetHistoryUseCaseTest {

    private val repository: HistoryRepository = mockk(relaxed = true)
    private val useCase = GetHistoryUseCase(repository)

    @Test
    fun `invoke delegates to repository getHistory`() {
        useCase()

        verify(exactly = 1) { repository.getHistory() }
    }

    @Test
    fun `invoke returns history entries from repository`() = runTest {
        val entries = listOf(
            HistoryEntry(landmarkId = "CL-001", filterIndex = 0, timestamp = 1_700_000_000_000L, entryType = HistoryEntryType.VIEW),
            HistoryEntry(landmarkId = "CL-085", filterIndex = 2, timestamp = 1_700_000_001_000L, entryType = HistoryEntryType.SAVE),
        )
        every { repository.getHistory() } returns flowOf(entries)

        val result = useCase().first()

        assertEquals(entries, result)
    }
}
