package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.repository.SettingsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetTelemetryConsentUseCaseTest {

    private val repository: SettingsRepository = mockk(relaxed = true)
    private val useCase = GetTelemetryConsentUseCase(repository)

    @Test
    fun `invoke delegates to repository isTelemetryEnabled`() {
        useCase()

        verify(exactly = 1) { repository.isTelemetryEnabled() }
    }

    @Test
    fun `invoke returns telemetry consent value from repository`() = runTest {
        every { repository.isTelemetryEnabled() } returns flowOf(true)

        val result = useCase().first()

        assertEquals(true, result)
    }
}
