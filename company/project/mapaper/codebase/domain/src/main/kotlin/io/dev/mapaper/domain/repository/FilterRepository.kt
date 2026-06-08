package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.FilterType
import kotlinx.coroutines.flow.Flow

interface FilterRepository {
    fun getActiveFilter(): Flow<FilterType>
    suspend fun setActiveFilter(filter: FilterType)
}
