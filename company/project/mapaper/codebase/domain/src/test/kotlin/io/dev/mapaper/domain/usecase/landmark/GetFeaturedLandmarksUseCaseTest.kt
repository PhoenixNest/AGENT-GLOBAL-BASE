package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.repository.LandmarkRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetFeaturedLandmarksUseCaseTest {

    private val repository: LandmarkRepository = mockk(relaxed = true)
    private val useCase = GetFeaturedLandmarksUseCase(repository)

    @Test
    fun `invoke delegates to repository getFeatured`() = runTest {
        every { repository.getFeatured() } returns flowOf(emptyList())

        useCase()

        verify(exactly = 1) { repository.getFeatured() }
    }

    @Test
    fun `invoke returns featured landmarks from repository`() = runTest {
        val landmarks = listOf(testLandmark("CL-085"), testLandmark("CL-125"))
        every { repository.getFeatured() } returns flowOf(landmarks)

        val result = useCase().first()

        assertEquals(landmarks, result)
    }

    private fun testLandmark(id: String = "CL-001") = Landmark(
        id = id, nameEn = "Test $id", name = "Test $id",
        type = LandmarkType.country, country = "Germany", city = "Berlin",
        lat = 52.5, lng = 13.4, zoom = 15.0, pitch = 45.0, bearing = 0.0,
        cameraMode = CameraMode.outdoor, featured = true, mapboxIconId = "",
    )
}
