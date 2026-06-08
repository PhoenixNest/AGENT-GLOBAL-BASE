package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.repository.LandmarkRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFeaturedLandmarksUseCase @Inject constructor(
    private val repository: LandmarkRepository,
) {
    operator fun invoke(): Flow<List<Landmark>> = repository.getFeatured()
}
