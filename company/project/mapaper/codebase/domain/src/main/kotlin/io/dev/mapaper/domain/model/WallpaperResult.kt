package io.dev.mapaper.domain.model

sealed class WallpaperResult {
    data class Success(val message: String = "") : WallpaperResult()
    data class Failure(val reason: String) : WallpaperResult()
}
