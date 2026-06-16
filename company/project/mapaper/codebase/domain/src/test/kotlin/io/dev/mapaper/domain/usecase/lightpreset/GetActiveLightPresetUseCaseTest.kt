package io.dev.mapaper.domain.usecase.lightpreset

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.service.LightPresetSelector
import io.mockk.*
import java.time.LocalTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetActiveLightPresetUseCaseTest {

    private val selector: LightPresetSelector = mockk(relaxed = true)
    private val useCase = GetActiveLightPresetUseCase(selector)

    @Test
    fun `invoke delegates to selector selectPreset`() {
        useCase()

        verify(exactly = 1) { selector.selectPreset(any()) }
    }

    @Test
    fun `invoke returns preset from selector`() {
        every { selector.selectPreset(any()) } returns LightPreset.DUSK

        val result = useCase()

        assertEquals(LightPreset.DUSK, result)
    }
}
