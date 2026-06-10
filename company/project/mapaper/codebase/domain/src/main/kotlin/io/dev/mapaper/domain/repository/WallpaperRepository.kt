package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget

// imageBytes is JPEG-compressed pixel data captured via PixelCopy in the presentation layer.
// ByteArray keeps this domain interface pure JVM — no android.graphics.Bitmap dependency.
interface WallpaperRepository {
    suspend fun save(imageBytes: ByteArray, landmarkId: String, filterType: FilterType): WallpaperResult
    suspend fun set(imageBytes: ByteArray, target: WallpaperTarget): WallpaperResult
}
