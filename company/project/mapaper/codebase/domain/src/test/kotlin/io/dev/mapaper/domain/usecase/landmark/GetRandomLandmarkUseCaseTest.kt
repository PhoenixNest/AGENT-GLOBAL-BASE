package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.repository.LandmarkRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GetRandomLandmarkUseCaseTest {

    private val repository: LandmarkRepository = mockk()
    private val useCase = GetRandomLandmarkUseCase(repository)

    @Test
    fun `invoke returns null when repository is empty`() = runTest {
        coEvery { repository.getAllSync() } returns emptyList()

        val result = useCase()
        assertTrue(result == null)
    }

    @Test
    fun `invoke returns a landmark from the list`() = runTest {
        val landmarks = (1..10).map { testLandmark("L$it") }
        coEvery { repository.getAllSync() } returns landmarks

        val result = useCase()
        assertNotNull(result)
        assertTrue(landmarks.any { it.id == result!!.id })
    }

    @Test
    fun `sliding window avoids repeats within N=60 calls`() = runTest {
        val landmarks = (1..100).map { testLandmark("L$it") }
        coEvery { repository.getAllSync() } returns landmarks

        // After 60 calls, the last 60 IDs should all be unique
        val results = (1..60).map { useCase()!! }
        val ids = results.map { it.id }
        // All 60 should be unique
        assertTrue(ids.toSet().size == 60, "Expected 60 unique IDs, got ${ids.toSet().size}")
    }

    @Test
    fun `window resets after exceeding 60 entries`() = runTest {
        val landmarks = (1..100).map { testLandmark("L$it") }
        coEvery { repository.getAllSync() } returns landmarks

        // Call 61 times — the 61st should still return a valid landmark
        val results = (1..61).map { useCase() }
        assertTrue(results.all { it != null })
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
