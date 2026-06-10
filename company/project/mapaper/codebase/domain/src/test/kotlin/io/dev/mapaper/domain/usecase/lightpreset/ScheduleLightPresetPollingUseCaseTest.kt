package io.dev.mapaper.domain.usecase.lightpreset

import app.cash.turbine.test
import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.service.LightPresetSelector
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalTime

class ScheduleLightPresetPollingUseCaseTest {

    private val selector: LightPresetSelector = mockk()
    private val useCase = ScheduleLightPresetPollingUseCase(selector)

    @Test
    fun `emits initial preset immediately`() = runTest {
        every { selector.selectPreset(any()) } returns LightPreset.DAY

        useCase().test {
            assertEquals(LightPreset.DAY, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits preset again after 60 seconds`() = runTest {
        var callCount = 0
        every { selector.selectPreset(any()) } answers {
            callCount++
            if (callCount == 1) LightPreset.DAY else LightPreset.DUSK
        }

        useCase().test {
            assertEquals(LightPreset.DAY, awaitItem())
            advanceTimeBy(60_001L)
            assertEquals(LightPreset.DUSK, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `selector is called with system default time`() = runTest {
        val selector2 = LightPresetSelector()
        val useCase2 = ScheduleLightPresetPollingUseCase(selector2)

        useCase2().test {
            // System time — just verify it returns a valid LightPreset
            val preset = awaitItem()
            assertEquals(true, LightPreset.entries.contains(preset))
            cancelAndIgnoreRemainingEvents()
        }
    }
}
