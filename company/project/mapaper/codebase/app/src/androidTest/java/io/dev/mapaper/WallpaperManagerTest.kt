package io.dev.mapaper

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.dev.mapaper.data.repository.WallpaperRepositoryImpl
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

/**
 * Instrumented test — verifies [WallpaperRepositoryImpl.set] with each [WallpaperTarget].
 * Requires SET_WALLPAPER permission (declared in AndroidManifest.xml, no runtime grant needed).
 *
 * The test uses a 1×1 JPEG byte array so the WallpaperManager call is fast and
 * does not visibly alter the device's actual wallpaper for long (< 300 ms).
 */
@RunWith(AndroidJUnit4::class)
class WallpaperManagerTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val repository = WallpaperRepositoryImpl(context)

    /** Creates the smallest valid JPEG: a 1×1 solid-color bitmap compressed at Q=50. */
    private fun minimalJpegBytes(): ByteArray {
        val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
            setPixel(0, 0, Color.BLACK)
        }
        return ByteArrayOutputStream().also { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, out)
        }.toByteArray()
    }

    @Test
    fun set_homeTarget_returnsSuccess() = runBlocking {
        val result = repository.set(minimalJpegBytes(), WallpaperTarget.HOME)
        assertTrue(
            "Expected WallpaperResult.Success for HOME target, got $result",
            result is WallpaperResult.Success,
        )
    }

    @Test
    fun set_lockTarget_returnsSuccess() = runBlocking {
        val result = repository.set(minimalJpegBytes(), WallpaperTarget.LOCK)
        assertTrue(
            "Expected WallpaperResult.Success for LOCK target, got $result",
            result is WallpaperResult.Success,
        )
    }

    @Test
    fun set_bothTarget_returnsSuccess() = runBlocking {
        val result = repository.set(minimalJpegBytes(), WallpaperTarget.BOTH)
        assertTrue(
            "Expected WallpaperResult.Success for BOTH target, got $result",
            result is WallpaperResult.Success,
        )
    }
}
