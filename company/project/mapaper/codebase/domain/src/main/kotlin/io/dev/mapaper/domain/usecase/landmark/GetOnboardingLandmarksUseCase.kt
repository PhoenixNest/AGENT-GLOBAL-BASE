package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.repository.LandmarkRepository
import javax.inject.Inject

/**
 * Supplies the nine landmarks shown on the onboarding "pick your first landmark" grid.
 *
 * The grid is a fixed, editorial set chosen for instant global recognition and geographic
 * spread — not simply the first nine featured rows, which would cluster in one region. The
 * curated ids are resolved against the bundled dataset; if the dataset is trimmed and any id
 * is missing, it falls back to the featured set so the grid is never short.
 */
class GetOnboardingLandmarksUseCase @Inject constructor(
    private val repository: LandmarkRepository,
) {
    operator fun invoke(): List<Landmark> {
        val byId = repository.getAllSync().associateBy { it.id }
        val curated = ONBOARDING_IDS.mapNotNull { byId[it] }
        return if (curated.size == ONBOARDING_IDS.size) {
            curated
        } else {
            repository.getAllSync().filter { it.featured }.take(ONBOARDING_IDS.size)
        }
    }

    companion object {
        /** Curated global landmarks for the onboarding grid, ordered by recognition then spread. */
        val ONBOARDING_IDS = listOf(
            "CL-085", // Eiffel Tower — Paris, France
            "CL-125", // Big Ben — London, United Kingdom
            "CL-105", // Colosseum — Rome, Italy
            "CL-268", // Burj Khalifa — Dubai, UAE
            "CL-215", // Tokyo Tower — Tokyo, Japan
            "CL-143", // Sagrada Família — Barcelona, Spain
            "CL-001", // Statue of Liberty — New York, USA
            "CL-273", // Sydney Opera House — Sydney, Australia
            "CL-065", // Frauenkirche — Munich, Germany
        )
    }
}
