package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.WallpaperRepository
import javax.inject.Inject

class SetWallpaperUseCase @Inject constructor(
    private val wallpaperRepository: WallpaperRepository,
) {
    suspend operator fun invoke(imageBytes: ByteArray, target: WallpaperTarget): WallpaperResult =
        wallpaperRepository.set(imageBytes, target)
}
