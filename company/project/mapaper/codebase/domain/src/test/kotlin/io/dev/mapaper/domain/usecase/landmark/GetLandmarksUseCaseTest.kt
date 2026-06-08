package io.dev.mapaper.domain.usecase.landmark

import app.cash.turbine.test
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.repository.LandmarkRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetLandmarksUseCaseTest {

    private val repository: LandmarkRepository = mockk()
    private val useCase = GetLandmarksUseCase(repository)

    @Test
    fun `invoke returns all landmarks from repository`() = runTest {
        val landmarks = listOf(testLandmark("L1"), testLandmark("L2"))
        every { repository.getAll() } returns flowOf(landmarks)

        useCase().test {
            assertEquals(landmarks, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke returns empty list when repository is empty`() = runTest {
        every { repository.getAll() } returns flowOf(emptyList())

        useCase().test {
            assertEquals(emptyList<Landmark>(), awaitItem())
            awaitComplete()
        }
    }

    private fun testLandmark(id: String) = Landmark(
        id = id,
        nameEn = "Name $id",
        name = "Name $id",
        type = LandmarkType.country,
        country = "Country",
        city = "City",
        lat = 0.0,
        lng = 0.0,
        zoom = 15.0,
        pitch = 0.0,
        bearing = 0.0,
        cameraMode = CameraMode.outdoor,
        featured = false,
        mapboxIconId = "",
    )
}
