package io.dev.mapaper.domain.service

import io.dev.mapaper.domain.model.LightPreset
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalTime

class LightPresetSelectorTest {

    private val selector = LightPresetSelector()

    @Test
    fun `hour 5 maps to DAWN`() {
        assertEquals(LightPreset.DAWN, selector.selectPreset(LocalTime.of(5, 0)))
    }

    @Test
    fun `hour 6 maps to DAWN`() {
        assertEquals(LightPreset.DAWN, selector.selectPreset(LocalTime.of(6, 59)))
    }

    @Test
    fun `hour 7 maps to DAY`() {
        assertEquals(LightPreset.DAY, selector.selectPreset(LocalTime.of(7, 0)))
    }

    @Test
    fun `noon maps to DAY`() {
        assertEquals(LightPreset.DAY, selector.selectPreset(LocalTime.of(12, 0)))
    }

    @Test
    fun `hour 17 maps to DAY`() {
        assertEquals(LightPreset.DAY, selector.selectPreset(LocalTime.of(17, 59)))
    }

    @Test
    fun `hour 18 maps to DUSK`() {
        assertEquals(LightPreset.DUSK, selector.selectPreset(LocalTime.of(18, 0)))
    }

    @Test
    fun `hour 19 maps to DUSK`() {
        assertEquals(LightPreset.DUSK, selector.selectPreset(LocalTime.of(19, 30)))
    }

    @Test
    fun `hour 20 maps to NIGHT`() {
        assertEquals(LightPreset.NIGHT, selector.selectPreset(LocalTime.of(20, 0)))
    }

    @Test
    fun `hour 23 maps to NIGHT`() {
        assertEquals(LightPreset.NIGHT, selector.selectPreset(LocalTime.of(23, 59)))
    }

    @Test
    fun `midnight maps to NIGHT`() {
        assertEquals(LightPreset.NIGHT, selector.selectPreset(LocalTime.of(0, 0)))
    }

    @Test
    fun `hour 4 maps to NIGHT`() {
        assertEquals(LightPreset.NIGHT, selector.selectPreset(LocalTime.of(4, 59)))
    }
}
