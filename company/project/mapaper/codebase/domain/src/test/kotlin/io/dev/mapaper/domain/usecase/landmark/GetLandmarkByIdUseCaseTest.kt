package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.repository.LandmarkRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class GetLandmarkByIdUseCaseTest {

    private val repository: LandmarkRepository = mockk(relaxed = true)
    private val useCase = GetLandmarkByIdUseCase(repository)

    @Test
    fun `invoke delegates id to repository getById`() = runTest {
        useCase("CL-001")

        coVerify(exactly = 1) { repository.getById("CL-001") }
    }

    @Test
    fun `invoke returns landmark when repository finds it`() = runTest {
        val landmark = testLandmark("CL-001")
        coEvery { repository.getById("CL-001") } returns landmark

        val result = useCase("CL-001")

        assertEquals(landmark, result)
    }

    @Test
    fun `invoke returns null when repository returns null`() = runTest {
        coEvery { repository.getById("CL-999") } returns null

        val result = useCase("CL-999")

        assertNull(result)
    }

    private fun testLandmark(id: String = "CL-001") = Landmark(
        id = id, nameEn = "Test $id", name = "Test $id",
        type = LandmarkType.country, country = "Germany", city = "Berlin",
        lat = 52.5, lng = 13.4, zoom = 15.0, pitch = 45.0, bearing = 0.0,
        cameraMode = CameraMode.outdoor, featured = false, mapboxIconId = "",
    )
}
