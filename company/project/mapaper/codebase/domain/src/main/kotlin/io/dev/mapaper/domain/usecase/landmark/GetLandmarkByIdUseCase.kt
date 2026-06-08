package io.dev.mapaper.domain.usecase.landmark

import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.repository.LandmarkRepository
import javax.inject.Inject

class GetLandmarkByIdUseCase @Inject constructor(
    private val repository: LandmarkRepository,
) {
    suspend operator fun invoke(id: String): Landmark? = repository.getById(id)
}
