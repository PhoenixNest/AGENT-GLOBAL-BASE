package io.dev.mapaper.domain.usecase.filter

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetActiveFilterUseCase @Inject constructor(
    private val filterRepository: FilterRepository,
) {
    operator fun invoke(): Flow<FilterType> = filterRepository.getActiveFilter()
}
