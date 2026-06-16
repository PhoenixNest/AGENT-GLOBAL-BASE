package io.dev.mapaper.domain.usecase.history

import io.dev.mapaper.domain.repository.HistoryRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ClearHistoryUseCaseTest {

    private val repository: HistoryRepository = mockk(relaxed = true)
    private val useCase = ClearHistoryUseCase(repository)

    @Test
    fun `invoke delegates to repository clearHistory`() = runTest {
        useCase()

        coVerify(exactly = 1) { repository.clearHistory() }
    }

    @Test
    fun `invoke calls clearHistory exactly once per invocation`() = runTest {
        useCase()
        useCase()

        coVerify(exactly = 2) { repository.clearHistory() }
    }
}
