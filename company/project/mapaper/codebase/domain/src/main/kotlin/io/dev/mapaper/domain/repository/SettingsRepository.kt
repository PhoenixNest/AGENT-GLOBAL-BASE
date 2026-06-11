package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.model.WallpaperTarget
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun isTelemetryEnabled(): Flow<Boolean>
    suspend fun setTelemetryEnabled(enabled: Boolean)
    fun isOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)
    fun getWallpaperTarget(): Flow<WallpaperTarget>
    suspend fun setWallpaperTarget(target: WallpaperTarget)
    fun isTutorialSeen(): Flow<Boolean>
    suspend fun setTutorialSeen(seen: Boolean)

    // Last viewed landmark — reopens the map where the user left off on the next launch.
    fun getLastLandmarkId(): Flow<String?>
    suspend fun setLastLandmarkId(id: String)

    // Map display settings (IDS §5.8, §10.1)
    fun isAutoLightPresetEnabled(): Flow<Boolean>
    suspend fun setAutoLightPresetEnabled(enabled: Boolean)
    fun getManualLightPreset(): Flow<LightPreset>
    suspend fun setManualLightPreset(preset: LightPreset)
    fun isShow3dLandmarksEnabled(): Flow<Boolean>
    suspend fun setShow3dLandmarksEnabled(enabled: Boolean)
    fun isShow3dBuildingsEnabled(): Flow<Boolean>
    suspend fun setShow3dBuildingsEnabled(enabled: Boolean)
    fun isAutoHideControlsEnabled(): Flow<Boolean>
    suspend fun setAutoHideControlsEnabled(enabled: Boolean)

    // Map label settings (IDS §5.8)
    fun isShowPlaceLabelsEnabled(): Flow<Boolean>
    suspend fun setShowPlaceLabelsEnabled(enabled: Boolean)
    fun isShowRoadLabelsEnabled(): Flow<Boolean>
    suspend fun setShowRoadLabelsEnabled(enabled: Boolean)
    fun isShowPoiLabelsEnabled(): Flow<Boolean>
    suspend fun setShowPoiLabelsEnabled(enabled: Boolean)
    fun isShowTransitLabelsEnabled(): Flow<Boolean>
    suspend fun setShowTransitLabelsEnabled(enabled: Boolean)
}
