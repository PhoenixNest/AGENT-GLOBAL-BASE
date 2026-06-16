package io.dev.mapaper.domain.usecase.settings

import io.dev.mapaper.domain.repository.SettingsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class IsOnboardingCompletedUseCaseTest {

    private val repository: SettingsRepository = mockk(relaxed = true)
    private val useCase = IsOnboardingCompletedUseCase(repository)

    @Test
    fun `invoke delegates to repository isOnboardingCompleted`() {
        useCase()

        verify(exactly = 1) { repository.isOnboardingCompleted() }
    }

    @Test
    fun `invoke returns onboarding completed status from repository`() = runTest {
        every { repository.isOnboardingCompleted() } returns flowOf(true)

        val result = useCase().first()

        assertEquals(true, result)
    }
}
