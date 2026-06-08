package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.repository.LandmarkRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchLandmarksUseCase @Inject constructor(
    private val repository: LandmarkRepository,
) {
    operator fun invoke(query: String): Flow<List<Landmark>> = repository.search(query)
}
