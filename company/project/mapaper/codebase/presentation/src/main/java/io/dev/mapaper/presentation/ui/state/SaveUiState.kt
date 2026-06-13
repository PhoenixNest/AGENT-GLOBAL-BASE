package io.dev.mapaper.presentation.ui.state

import android.graphics.Bitmap
import io.dev.mapaper.domain.model.WallpaperTarget

data class SaveUiState(
    val capturedBitmap: Bitmap? = null,
    val wallpaperTarget: WallpaperTarget = WallpaperTarget.BOTH,
    val isSaving: Boolean = false,
    val saveResult: SaveResult? = null,
)

sealed class SaveResult {
    data object WallpaperSet : SaveResult()
    data object SavedToGallery : SaveResult()
    data class Error(val message: String) : SaveResult()
}
