package io.dev.mapaper.domain.usecase.landmark

import app.cash.turbine.test
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.repository.LandmarkRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SearchLandmarksUseCaseTest {

    private val repository: LandmarkRepository = mockk()
    private val useCase = SearchLandmarksUseCase(repository)

    @Test
    fun `invoke delegates query to repository search`() = runTest {
        val querySlot = slot<String>()
        val results = listOf(testLandmark("L1"))
        every { repository.search(capture(querySlot)) } returns flowOf(results)

        useCase("paris").test {
            assertEquals(results, awaitItem())
            awaitComplete()
        }
        assertEquals("paris", querySlot.captured)
    }

    @Test
    fun `invoke returns empty list when nothing matches`() = runTest {
        every { repository.search(any()) } returns flowOf(emptyList())

        useCase("xyznotfound").test {
            assertEquals(emptyList<Landmark>(), awaitItem())
            awaitComplete()
        }
    }

    private fun testLandmark(id: String) = Landmark(
        id = id,
        nameEn = "Paris",
        name = "Paris",
        type = LandmarkType.country,
        country = "France",
        city = "Paris",
        lat = 48.8566,
        lng = 2.3522,
        zoom = 14.0,
        pitch = 0.0,
        bearing = 0.0,
        cameraMode = CameraMode.outdoor,
        featured = true,
        mapboxIconId = "",
    )
}
