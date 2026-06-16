package io.dev.mapaper.domain.usecase.settings

import io.dev.mapaper.domain.repository.SettingsRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class SetTutorialSeenUseCaseTest {

    private val repository: SettingsRepository = mockk(relaxed = true)
    private val useCase = SetTutorialSeenUseCase(repository)

    @Test
    fun `invoke delegates seen flag to repository setTutorialSeen`() = runTest {
        useCase(true)

        coVerify(exactly = 1) { repository.setTutorialSeen(true) }
    }

    @Test
    fun `invoke passes false seen flag correctly to repository`() = runTest {
        useCase(false)

        coVerify(exactly = 1) { repository.setTutorialSeen(false) }
    }
}
