package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.repository.SettingsRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class SetTelemetryConsentUseCaseTest {

    private val repository: SettingsRepository = mockk(relaxed = true)
    private val useCase = SetTelemetryConsentUseCase(repository)

    @Test
    fun `invoke delegates enabled flag to repository setTelemetryEnabled`() = runTest {
        useCase(true)

        coVerify(exactly = 1) { repository.setTelemetryEnabled(true) }
    }

    @Test
    fun `invoke passes disabled flag correctly to repository`() = runTest {
        useCase(false)

        coVerify(exactly = 1) { repository.setTelemetryEnabled(false) }
    }
}
