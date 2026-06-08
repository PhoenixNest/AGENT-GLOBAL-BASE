package io.dev.mapaper.domain.usecase.history

import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.model.HistoryEntryType
import io.dev.mapaper.domain.repository.HistoryRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class AddHistoryEntryUseCaseTest {

    private val repository: HistoryRepository = mockk(relaxed = true)
    private val useCase = AddHistoryEntryUseCase(repository)

    @Test
    fun `invoke delegates entry to repository addEntry`() = runTest {
        val entry = HistoryEntry(
            landmarkId = "CL-001",
            filterIndex = 2,
            timestamp = 1_700_000_000_000L,
            entryType = HistoryEntryType.VIEW,
        )

        useCase(entry)

        coVerify(exactly = 1) { repository.addEntry(entry) }
    }

    @Test
    fun `invoke passes SAVE entry type correctly`() = runTest {
        val entry = HistoryEntry(
            landmarkId = "CL-042",
            filterIndex = 5,
            timestamp = 1_700_000_001_000L,
            entryType = HistoryEntryType.SAVE,
        )

        useCase(entry)

        coVerify(exactly = 1) { repository.addEntry(entry) }
    }
}
