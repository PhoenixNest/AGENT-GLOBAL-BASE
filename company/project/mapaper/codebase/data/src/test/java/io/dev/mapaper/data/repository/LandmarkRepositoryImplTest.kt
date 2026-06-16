package io.dev.mapaper.data.repository

import io.dev.mapaper.data.source.LandmarkJsonDataSource
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class LandmarkRepositoryImplTest {

    private val dataSource = mockk<LandmarkJsonDataSource>()
    private lateinit var impl: LandmarkRepositoryImpl

    private val landmarks = listOf(
        landmark("CL-001", "Eiffel Tower", featured = true),
        landmark("CL-002", "Berlin Wall", featured = true),
        landmark("CL-003", "Tokyo Tower", featured = false),
    )

    @BeforeEach
    fun setUp() {
        every { dataSource.landmarks } returns landmarks
        impl = LandmarkRepositoryImpl(dataSource)
    }

    @Test
    fun `getAll emits all landmarks from data source`() = runTest {
        val result = impl.getAll().first()
        assertEquals(landmarks, result)
    }

    @Test
    fun `getFeatured emits only featured landmarks`() = runTest {
        val result = impl.getFeatured().first()
        assertEquals(2, result.size)
        assertTrue(result.all { it.featured })
    }

    @Test
    fun `search matches nameEn case insensitively`() = runTest {
        val result = impl.search("berlin").first()
        assertEquals(1, result.size)
        assertTrue(result[0].nameEn.contains("Berlin", ignoreCase = true))
    }

    @Test
    fun `getById returns landmark with matching id`() = runTest {
        val result = impl.getById("CL-002")
        assertEquals("CL-002", result?.id)
        assertEquals("Berlin Wall", result?.nameEn)
    }

    @Test
    fun `getAllSync returns same list as getAll`() = runTest {
        val fromSync = impl.getAllSync()
        val fromFlow = impl.getAll().first()
        assertEquals(fromFlow, fromSync)
    }

    private fun landmark(id: String, nameEn: String, featured: Boolean = false) = Landmark(
        id = id,
        nameEn = nameEn,
        name = nameEn,
        type = LandmarkType.country,
        country = "Germany",
        city = "Berlin",
        lat = 52.5,
        lng = 13.4,
        zoom = 15.0,
        pitch = 45.0,
        bearing = 0.0,
        cameraMode = CameraMode.outdoor,
        featured = featured,
        mapboxIconId = "",
    )
}
