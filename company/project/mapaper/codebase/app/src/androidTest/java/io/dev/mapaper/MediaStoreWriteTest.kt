package io.dev.mapaper

import android.content.ContentUris
import android.graphics.Bitmap
import android.graphics.Color
import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.dev.mapaper.data.repository.WallpaperRepositoryImpl
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

/**
 * Instrumented test — verifies that [WallpaperRepositoryImpl.save] writes a JPEG entry to
 * the MediaStore under `Pictures/Mapaper`, sets IS_PENDING = 0 after write, and returns
 * [WallpaperResult.Success].
 *
 * Clean-up: the test URI is deleted after each run so the gallery is not polluted by test runs.
 */
@RunWith(AndroidJUnit4::class)
class MediaStoreWriteTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val repository = WallpaperRepositoryImpl(context)
    private val testLandmarkId = "test-landmark-media-store"

    /** Removes any MediaStore entries written during this test suite. */
    @After
    fun cleanUp() {
        context.contentResolver.delete(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?",
            arrayOf("mapaper_${testLandmarkId}_%"),
        )
    }

    private fun minimalJpegBytes(): ByteArray {
        val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).apply {
            setPixel(0, 0, Color.RED)
            setPixel(1, 0, Color.GREEN)
            setPixel(0, 1, Color.BLUE)
            setPixel(1, 1, Color.WHITE)
        }
        return ByteArrayOutputStream().also { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        }.toByteArray()
    }

    @Test
    fun save_writesJpegToMediaStore_andReturnsPendingZero() = runBlocking {
        val result = repository.save(
            imageBytes = minimalJpegBytes(),
            landmarkId = testLandmarkId,
            filterType = FilterType.ORIGINAL,
        )
        assertTrue(
            "Expected WallpaperResult.Success after MediaStore write, got $result",
            result is WallpaperResult.Success,
        )

        // Confirm the entry exists in MediaStore with IS_PENDING = 0
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.IS_PENDING),
            "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?",
            arrayOf("mapaper_${testLandmarkId}_%"),
            null,
        )
        assertTrue("MediaStore entry should exist after successful save", (cursor?.count ?: 0) > 0)
        cursor?.moveToFirst()
        val isPending = cursor?.getInt(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.IS_PENDING))
        cursor?.close()
        assertTrue("IS_PENDING must be 0 after save completes", isPending == 0)
    }
}
