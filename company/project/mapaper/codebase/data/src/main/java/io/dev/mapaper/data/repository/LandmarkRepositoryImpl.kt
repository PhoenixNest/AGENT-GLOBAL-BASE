package io.dev.mapaper.data.repository

import io.dev.mapaper.data.source.LandmarkJsonDataSource
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.repository.LandmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LandmarkRepositoryImpl @Inject constructor(
    private val dataSource: LandmarkJsonDataSource,
) : LandmarkRepository {

    override fun getAll(): Flow<List<Landmark>> = flowOf(dataSource.landmarks)

    override fun getFeatured(): Flow<List<Landmark>> =
        flowOf(dataSource.landmarks.filter { it.featured })

    override fun search(query: String): Flow<List<Landmark>> {
        val q = query.lowercase()
        return flowOf(
            dataSource.landmarks.filter {
                it.nameEn.lowercase().contains(q) ||
                    it.name.lowercase().contains(q) ||
                    it.country.lowercase().contains(q)
            },
        )
    }

    override suspend fun getById(id: String): Landmark? =
        dataSource.landmarks.find { it.id == id }

    override fun getAllSync(): List<Landmark> = dataSource.landmarks
}
