package io.dev.mapaper.domain.usecase.lightpreset

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.repository.SettingsRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class SetLightPresetUseCaseTest {

    private val repository: SettingsRepository = mockk(relaxed = true)
    private val useCase = SetLightPresetUseCase(repository)

    @Test
    fun `invoke completes without throwing for any preset`() = runTest {
        useCase(LightPreset.NIGHT)
    }

    @Test
    fun `invoke does not interact with settings repository at v1`() = runTest {
        useCase(LightPreset.DAY)

        coVerify(exactly = 0) { repository.setManualLightPreset(any()) }
    }
}
