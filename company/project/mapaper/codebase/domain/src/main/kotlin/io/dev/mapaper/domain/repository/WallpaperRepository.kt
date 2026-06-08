package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget

interface WallpaperRepository {
    suspend fun save(landmarkId: String, filterType: FilterType): WallpaperResult
    suspend fun set(target: WallpaperTarget): WallpaperResult
}
