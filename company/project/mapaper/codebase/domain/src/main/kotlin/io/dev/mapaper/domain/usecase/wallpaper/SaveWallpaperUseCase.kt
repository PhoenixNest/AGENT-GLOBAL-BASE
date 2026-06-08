package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.repository.WallpaperRepository
import javax.inject.Inject

// Stub at Phase 2: full PixelCopy + WallpaperManager implementation in Phase 4.
class SaveWallpaperUseCase @Inject constructor(
    private val wallpaperRepository: WallpaperRepository,
) {
    suspend operator fun invoke(landmarkId: String, filterType: FilterType): WallpaperResult =
        wallpaperRepository.save(landmarkId, filterType)
}
