package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.Landmark
import kotlinx.coroutines.flow.Flow

interface LandmarkRepository {
    fun getAll(): Flow<List<Landmark>>
    fun getFeatured(): Flow<List<Landmark>>
    fun search(query: String): Flow<List<Landmark>>
    suspend fun getById(id: String): Landmark?
    fun getAllSync(): List<Landmark> // Used by GetRandomLandmarkUseCase (sliding window)
}
