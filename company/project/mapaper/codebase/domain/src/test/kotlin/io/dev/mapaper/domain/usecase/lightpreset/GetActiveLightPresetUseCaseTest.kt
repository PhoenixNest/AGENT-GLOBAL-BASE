package io.dev.mapaper.domain.usecase.lightpreset

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.service.LightPresetSelector
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetActiveLightPresetUseCaseTest {

    private val selector: LightPresetSelector = mockk(relaxed = true)
    private val useCase = GetActiveLightPresetUseCase(selector)

    @Test
    fun `invoke delegates to selector selectPreset`() {
        useCase()

        verify(exactly = 1) { selector.selectPreset() }
    }

    @Test
    fun `invoke returns preset from selector`() {
        every { selector.selectPreset() } returns LightPreset.DUSK

        val result = useCase()

        assertEquals(LightPreset.DUSK, result)
    }
}
