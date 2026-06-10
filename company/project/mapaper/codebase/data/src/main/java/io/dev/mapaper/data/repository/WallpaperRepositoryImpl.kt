package io.dev.mapaper.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.WallpaperRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WallpaperRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : WallpaperRepository {

    override suspend fun save(
        imageBytes: ByteArray,
        landmarkId: String,
        filterType: FilterType,
    ): WallpaperResult = TODO("Phase 4B Agent-B: MediaStore scoped write")

    override suspend fun set(
        imageBytes: ByteArray,
        target: WallpaperTarget,
    ): WallpaperResult = TODO("Phase 4B Agent-B: WallpaperManager.setBitmap")
}
