package io.dev.mapaper.presentation.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.PixelCopy
import android.view.View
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
            runCatching { performPixelCopy(rootView) }
                .onSuccess { bitmap -> _uiState.update { it.copy(capturedBitmap = bitmap) } }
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

    // Wraps PixelCopy.request() in a suspendCancellableCoroutine — the 3s timeout is the harness
    // boundary (L3 error_boundary pattern): any GPU-pipeline stall surfaces as Failure, not a hang.
    private suspend fun performPixelCopy(rootView: View): Bitmap = withTimeout(3_000) {
        suspendCancellableCoroutine { continuation ->
            val bitmap = Bitmap.createBitmap(rootView.width, rootView.height, Bitmap.Config.ARGB_8888)
            val window = (rootView.context as? android.app.Activity)?.window
                ?: run {
                    continuation.cancel(IllegalStateException("Cannot get Window from View context"))
                    return@suspendCancellableCoroutine
                }
            PixelCopy.request(
                window,
                bitmap,
                { copyResult ->
                    if (copyResult == PixelCopy.SUCCESS) {
                        continuation.resume(bitmap)
                    } else {
                        continuation.cancel(IllegalStateException("PixelCopy failed: $copyResult"))
                    }
                },
                android.os.Handler(android.os.Looper.getMainLooper()),
            )
        }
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
