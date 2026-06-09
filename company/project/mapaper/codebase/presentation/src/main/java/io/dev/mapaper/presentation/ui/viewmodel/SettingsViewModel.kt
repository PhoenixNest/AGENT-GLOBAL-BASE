package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.domain.usecase.wallpaper.GetTelemetryConsentUseCase
import io.dev.mapaper.domain.usecase.wallpaper.SetTelemetryConsentUseCase
import io.dev.mapaper.presentation.ui.state.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Drives the full SettingsSheet — all four IDS §5.8 sections. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getTelemetryConsentUseCase: GetTelemetryConsentUseCase,
    private val setTelemetryConsentUseCase: SetTelemetryConsentUseCase,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            launch { getTelemetryConsentUseCase().collect { v -> _uiState.update { it.copy(telemetryEnabled = v) } } }
            launch { settingsRepository.getWallpaperTarget().collect { v -> _uiState.update { it.copy(wallpaperTarget = v) } } }
            launch { settingsRepository.isAutoLightPresetEnabled().collect { v -> _uiState.update { it.copy(autoLightPreset = v) } } }
            launch { settingsRepository.getManualLightPreset().collect { v -> _uiState.update { it.copy(manualLightPreset = v) } } }
            launch { settingsRepository.isShow3dLandmarksEnabled().collect { v -> _uiState.update { it.copy(show3dLandmarks = v) } } }
            launch { settingsRepository.isShow3dBuildingsEnabled().collect { v -> _uiState.update { it.copy(show3dBuildings = v) } } }
            launch { settingsRepository.isAutoHideControlsEnabled().collect { v -> _uiState.update { it.copy(autoHideControls = v) } } }
            launch { settingsRepository.isShowPlaceLabelsEnabled().collect { v -> _uiState.update { it.copy(showPlaceLabels = v) } } }
            launch { settingsRepository.isShowRoadLabelsEnabled().collect { v -> _uiState.update { it.copy(showRoadLabels = v) } } }
            launch { settingsRepository.isShowPoiLabelsEnabled().collect { v -> _uiState.update { it.copy(showPoiLabels = v) } } }
            launch { settingsRepository.isShowTransitLabelsEnabled().collect { v -> _uiState.update { it.copy(showTransitLabels = v) } } }
        }
    }

    fun setTelemetryEnabled(enabled: Boolean) {
        viewModelScope.launch { setTelemetryConsentUseCase(enabled) }
    }

    fun setWallpaperTarget(target: WallpaperTarget) {
        viewModelScope.launch { settingsRepository.setWallpaperTarget(target) }
    }

    fun setAutoLightPreset(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoLightPresetEnabled(enabled) }
    }

    fun setManualLightPreset(preset: LightPreset) {
        viewModelScope.launch { settingsRepository.setManualLightPreset(preset) }
    }

    fun setShow3dLandmarks(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShow3dLandmarksEnabled(enabled) }
    }

    fun setShow3dBuildings(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShow3dBuildingsEnabled(enabled) }
    }

    fun setAutoHideControls(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoHideControlsEnabled(enabled) }
    }

    fun setShowPlaceLabels(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowPlaceLabelsEnabled(enabled) }
    }

    fun setShowRoadLabels(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowRoadLabelsEnabled(enabled) }
    }

    fun setShowPoiLabels(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowPoiLabelsEnabled(enabled) }
    }

    fun setShowTransitLabels(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowTransitLabelsEnabled(enabled) }
    }
}
