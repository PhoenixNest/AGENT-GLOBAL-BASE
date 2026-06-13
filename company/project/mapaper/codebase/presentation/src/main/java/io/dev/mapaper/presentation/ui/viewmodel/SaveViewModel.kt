package io.dev.mapaper.presentation.ui.viewmodel

import android.app.Activity
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.View
import android.view.Window
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.domain.usecase.wallpaper.SaveWallpaperUseCase
import io.dev.mapaper.domain.usecase.wallpaper.SetWallpaperUseCase
import io.dev.mapaper.presentation.ui.state.SaveResult
import io.dev.mapaper.presentation.ui.state.SaveUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class SaveViewModel @Inject constructor(
    private val saveWallpaperUseCase: SaveWallpaperUseCase,
    private val setWallpaperUseCase: SetWallpaperUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SaveUiState())
    val uiState: StateFlow<SaveUiState> = _uiState.asStateFlow()

    fun captureMap(rootView: View, landmark: Landmark, filterType: FilterType) {
        viewModelScope.launch {
            val target = settingsRepository.getWallpaperTarget().first()
            _uiState.update { it.copy(isSaving = true, wallpaperTarget = target, capturedBitmap = null) }
            runCatching { captureWindowToBitmap(rootView) }
                // Clear isSaving once the capture lands so the preview's "Set Wallpaper" button is
                // enabled (not stuck on its progress spinner). isSaving is re-armed by confirmSave /
                // saveToGalleryOnly for the actual wallpaper write.
                .onSuccess { bitmap -> _uiState.update { it.copy(capturedBitmap = bitmap, isSaving = false) } }
                .onFailure { t ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            saveResult = SaveResult.Error(t.message ?: "Capture failed"),
                        )
                    }
                }
        }
    }

    // Captures the live window surface — including the Mapbox GL SurfaceView and the AGSL filter
    // render effect — into a Bitmap via PixelCopy. A plain View.draw(Canvas) cannot read a
    // SurfaceView's hardware buffer and produced a blank/black frame; PixelCopy reads the
    // composited window pixels directly. The 3-second timeout fences a stalled copy so it fails
    // fast instead of hanging the save flow.
    private suspend fun captureWindowToBitmap(view: View): Bitmap = withTimeout(3_000) {
        val window = view.findWindow() ?: error("No window available to capture")
        val width = view.width.coerceAtLeast(1)
        val height = view.height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val location = IntArray(2)
        view.getLocationInWindow(location)
        val srcRect = Rect(location[0], location[1], location[0] + width, location[1] + height)
        suspendCancellableCoroutine { continuation ->
            PixelCopy.request(
                window,
                srcRect,
                bitmap,
                { result ->
                    if (result == PixelCopy.SUCCESS) {
                        continuation.resume(bitmap)
                    } else {
                        continuation.cancel(IllegalStateException("PixelCopy failed (code $result)"))
                    }
                },
                Handler(Looper.getMainLooper()),
            )
        }
    }

    private fun View.findWindow(): Window? {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx.window
            ctx = ctx.baseContext
        }
        return null
    }

    fun setWallpaperTarget(target: WallpaperTarget) {
        viewModelScope.launch {
            settingsRepository.setWallpaperTarget(target)
            _uiState.update { it.copy(wallpaperTarget = target) }
        }
    }

    fun confirmSave(landmark: Landmark, filterType: FilterType) {
        val bitmap = _uiState.value.capturedBitmap ?: return
        val target = _uiState.value.wallpaperTarget
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val imageBytes = withContext(Dispatchers.Default) {
                val baos = java.io.ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, baos)
                baos.toByteArray()
            }
            val setResult = setWallpaperUseCase(imageBytes, target)
            val saveResult = saveWallpaperUseCase(imageBytes, landmark.id, filterType)
            val finalResult = when {
                setResult is WallpaperResult.Success -> SaveResult.WallpaperSet
                saveResult is WallpaperResult.Success -> SaveResult.SavedToGallery
                else -> SaveResult.Error(
                    (setResult as? WallpaperResult.Failure)?.reason ?: "Unknown error",
                )
            }
            _uiState.update { it.copy(isSaving = false, saveResult = finalResult) }
        }
    }

    fun saveToGalleryOnly(landmark: Landmark, filterType: FilterType) {
        val bitmap = _uiState.value.capturedBitmap ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val imageBytes = withContext(Dispatchers.Default) {
                val baos = java.io.ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, baos)
                baos.toByteArray()
            }
            val result = saveWallpaperUseCase(imageBytes, landmark.id, filterType)
            val finalResult = if (result is WallpaperResult.Success) {
                SaveResult.SavedToGallery
            } else {
                SaveResult.Error((result as WallpaperResult.Failure).reason)
            }
            _uiState.update { it.copy(isSaving = false, saveResult = finalResult) }
        }
    }

    fun cancelSave() {
        _uiState.update { SaveUiState() }
    }

    fun clearResult() {
        _uiState.update { it.copy(saveResult = null) }
    }
}
