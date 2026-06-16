package io.dev.mapaper.data.source

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LandmarkDataSourceIntegrationTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val dataSource = LandmarkJsonDataSource(context, json)

    @Test
    fun landmarksListContainsExactly350Entries() {
        assertEquals(350, dataSource.landmarks.size)
    }

    @Test
    fun allLandmarksHaveNonBlankNameEn() {
        assertTrue(dataSource.landmarks.all { it.nameEn.isNotBlank() })
    }

    @Test
    fun allLandmarksHaveValidLatLngBounds() {
        assertTrue(dataSource.landmarks.all { it.lat in -90.0..90.0 && it.lng in -180.0..180.0 })
    }
}
