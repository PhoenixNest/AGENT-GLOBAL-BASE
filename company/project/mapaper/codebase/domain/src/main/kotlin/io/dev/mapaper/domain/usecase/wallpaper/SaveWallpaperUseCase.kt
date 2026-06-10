package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.repository.WallpaperRepository
import javax.inject.Inject

class SaveWallpaperUseCase @Inject constructor(
    private val wallpaperRepository: WallpaperRepository,
) {
    suspend operator fun invoke(
        imageBytes: ByteArray,
        landmarkId: String,
        filterType: FilterType,
    ): WallpaperResult = wallpaperRepository.save(imageBytes, landmarkId, filterType)
}
