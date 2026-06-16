package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.repository.LandmarkRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GetOnboardingLandmarksUseCaseTest {

    private val repository: LandmarkRepository = mockk(relaxed = true)
    private val useCase = GetOnboardingLandmarksUseCase(repository)

    @Test
    fun `invoke returns curated landmarks when all ids are present`() {
        val allLandmarks = GetOnboardingLandmarksUseCase.ONBOARDING_IDS.map { testLandmark(it) }
        every { repository.getAllSync() } returns allLandmarks

        val result = useCase()

        assertEquals(GetOnboardingLandmarksUseCase.ONBOARDING_IDS.size, result.size)
        assertEquals(GetOnboardingLandmarksUseCase.ONBOARDING_IDS, result.map { it.id })
    }

    @Test
    fun `invoke falls back to featured set when curated ids are missing`() {
        val featuredLandmarks = List(9) { i -> testLandmark("FL-00${i + 1}", featured = true) }
        every { repository.getAllSync() } returns featuredLandmarks

        val result = useCase()

        assertEquals(GetOnboardingLandmarksUseCase.ONBOARDING_IDS.size, result.size)
        assertEquals(featuredLandmarks, result)
    }

    @Test
    fun `invoke delegates to repository getAllSync`() {
        every { repository.getAllSync() } returns emptyList()

        useCase()

        verify(atLeast = 1) { repository.getAllSync() }
    }

    private fun testLandmark(id: String = "CL-001", featured: Boolean = false) = Landmark(
        id = id, nameEn = "Test $id", name = "Test $id",
        type = LandmarkType.country, country = "Germany", city = "Berlin",
        lat = 52.5, lng = 13.4, zoom = 15.0, pitch = 45.0, bearing = 0.0,
        cameraMode = CameraMode.outdoor, featured = featured, mapboxIconId = "",
    )
}
