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

class IsTutorialSeenUseCaseTest {

    private val repository: SettingsRepository = mockk(relaxed = true)
    private val useCase = IsTutorialSeenUseCase(repository)

    @Test
    fun `invoke delegates to repository isTutorialSeen`() {
        useCase()

        verify(exactly = 1) { repository.isTutorialSeen() }
    }

    @Test
    fun `invoke returns tutorial seen status from repository`() = runTest {
        every { repository.isTutorialSeen() } returns flowOf(false)

        val result = useCase().first()

        assertEquals(false, result)
    }
}
