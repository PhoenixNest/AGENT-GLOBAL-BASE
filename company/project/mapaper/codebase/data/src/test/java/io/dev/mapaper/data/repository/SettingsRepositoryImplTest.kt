package io.dev.mapaper.data.repository

import io.dev.mapaper.domain.model.LightPreset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SettingsRepositoryImplTest {

    private lateinit var fakeDataStore: FakeDataStore
    private lateinit var impl: SettingsRepositoryImpl

    @BeforeEach
    fun setUp() {
        fakeDataStore = FakeDataStore()
        impl = SettingsRepositoryImpl(fakeDataStore)
    }

    @Test
    fun `isTelemetryEnabled returns false by default`() = runTest {
        assertFalse(impl.isTelemetryEnabled().first())
    }

    @Test
    fun `setTelemetryEnabled true persists and isTelemetryEnabled emits true`() = runTest {
        impl.setTelemetryEnabled(true)
        assertTrue(impl.isTelemetryEnabled().first())
    }

    @Test
    fun `isOnboardingCompleted returns false by default`() = runTest {
        assertFalse(impl.isOnboardingCompleted().first())
    }

    @Test
    fun `setOnboardingCompleted true persists and isOnboardingCompleted emits true`() = runTest {
        impl.setOnboardingCompleted(true)
        assertTrue(impl.isOnboardingCompleted().first())
    }

    @Test
    fun `getManualLightPreset returns DAY by default`() = runTest {
        assertEquals(LightPreset.DAY, impl.getManualLightPreset().first())
    }

    @Test
    fun `setManualLightPreset DUSK persists and getManualLightPreset emits DUSK`() = runTest {
        impl.setManualLightPreset(LightPreset.DUSK)
        assertEquals(LightPreset.DUSK, impl.getManualLightPreset().first())
    }
}
