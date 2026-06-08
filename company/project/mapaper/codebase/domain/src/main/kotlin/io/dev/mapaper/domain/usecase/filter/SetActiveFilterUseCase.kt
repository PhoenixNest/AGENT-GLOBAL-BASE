package io.dev.mapaper.domain.usecase.filter

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.repository.FilterRepository
import javax.inject.Inject

class SetActiveFilterUseCase @Inject constructor(
    private val filterRepository: FilterRepository,
) {
    suspend operator fun invoke(filter: FilterType) = filterRepository.setActiveFilter(filter)
}
