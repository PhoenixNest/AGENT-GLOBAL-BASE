package io.dev.mapaper.domain.usecase.settings

import io.dev.mapaper.domain.repository.SettingsRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class SetOnboardingCompletedUseCaseTest {

    private val repository: SettingsRepository = mockk(relaxed = true)
    private val useCase = SetOnboardingCompletedUseCase(repository)

    @Test
    fun `invoke delegates completed flag to repository setOnboardingCompleted`() = runTest {
        useCase(true)

        coVerify(exactly = 1) { repository.setOnboardingCompleted(true) }
    }

    @Test
    fun `invoke passes false flag correctly to repository`() = runTest {
        useCase(false)

        coVerify(exactly = 1) { repository.setOnboardingCompleted(false) }
    }
}
