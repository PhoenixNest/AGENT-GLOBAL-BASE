package io.dev.mapaper.data.repository

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.WallpaperRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WallpaperRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : WallpaperRepository {

    override suspend fun set(
        imageBytes: ByteArray,
        target: WallpaperTarget,
    ): WallpaperResult = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                ?: throw IOException("Failed to decode image bytes into Bitmap")
            val which = when (target) {
                WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, which)
            WallpaperResult.Success()
        }.getOrElse { throwable ->
            WallpaperResult.Failure(throwable.message ?: "WallpaperManager failed")
        }
    }

    override suspend fun save(
        imageBytes: ByteArray,
        landmarkId: String,
        filterType: FilterType,
    ): WallpaperResult = withContext(Dispatchers.IO) {
        runCatching {
            val filename =
                "mapaper_${landmarkId}_${filterType.name.lowercase()}_${System.currentTimeMillis()}.jpg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Mapaper")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("MediaStore insert returned null URI")
            resolver.openOutputStream(uri)?.use { stream ->
                stream.write(imageBytes)
            } ?: throw IOException("Failed to open MediaStore output stream")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            WallpaperResult.Success()
        }.getOrElse { throwable ->
            WallpaperResult.Failure(throwable.message ?: "Gallery save failed")
        }
    }
}
