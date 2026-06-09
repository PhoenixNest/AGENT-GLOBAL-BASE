package io.dev.mapaper.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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

/**
 * Drives the SettingsSheet — telemetry toggle and wallpaper-set destination.
 *
 * SettingsRepository is injected directly for wallpaper target because no dedicated
 * UseCase was created in Phase 2. A Phase 5 polish task would extract
 * GetWallpaperTargetUseCase / SetWallpaperTargetUseCase if the Stage 6 review panel
 * flags this as a clean-architecture gap (CTO note, ADR-002).
 */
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
            launch {
                getTelemetryConsentUseCase().collect { enabled ->
                    _uiState.update { it.copy(telemetryEnabled = enabled) }
                }
            }
            launch {
                settingsRepository.getWallpaperTarget().collect { target ->
                    _uiState.update { it.copy(wallpaperTarget = target) }
                }
            }
        }
    }

    /** Persists consent flag via SetTelemetryConsentUseCase → SettingsRepositoryImpl → DataStore. */
    fun setTelemetryEnabled(enabled: Boolean) {
        viewModelScope.launch { setTelemetryConsentUseCase(enabled) }
    }

    /** Persists the wallpaper-set destination (HOME / LOCK / BOTH) directly via the repository. */
    fun setWallpaperTarget(target: WallpaperTarget) {
        viewModelScope.launch { settingsRepository.setWallpaperTarget(target) }
    }
}
