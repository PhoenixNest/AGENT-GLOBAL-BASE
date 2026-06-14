package io.dev.mapaper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import io.dev.mapaper.data.di.DataModule.AUTO_HIDE_CONTROLS
import io.dev.mapaper.data.di.DataModule.TUTORIAL_SEEN
import io.dev.mapaper.data.di.DataModule.LAST_LANDMARK_ID
import io.dev.mapaper.data.di.DataModule.AUTO_LIGHT_PRESET
import io.dev.mapaper.data.di.DataModule.MANUAL_LIGHT_PRESET
import io.dev.mapaper.data.di.DataModule.ONBOARDING_COMPLETED
import io.dev.mapaper.data.di.DataModule.SHOW_3D_BUILDINGS
import io.dev.mapaper.data.di.DataModule.SHOW_3D_LANDMARKS
import io.dev.mapaper.data.di.DataModule.SHOW_PLACE_LABELS
import io.dev.mapaper.data.di.DataModule.SHOW_POI_LABELS
import io.dev.mapaper.data.di.DataModule.SHOW_ROAD_LABELS
import io.dev.mapaper.data.di.DataModule.SHOW_TRANSIT_LABELS
import io.dev.mapaper.data.di.DataModule.TELEMETRY_ENABLED
import io.dev.mapaper.data.di.DataModule.WALLPAPER_TARGET
import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override fun isTelemetryEnabled(): Flow<Boolean> =
        dataStore.data.map { it[TELEMETRY_ENABLED] ?: false }

    override suspend fun setTelemetryEnabled(enabled: Boolean) {
        dataStore.edit { it[TELEMETRY_ENABLED] = enabled }
    }

    override fun isOnboardingCompleted(): Flow<Boolean> =
        dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    override fun getWallpaperTarget(): Flow<WallpaperTarget> =
        dataStore.data.map { prefs ->
            // SEC-P2-002: entries.firstOrNull degrades gracefully to the default on DataStore
            // corruption or a future enum rename, instead of crashing with IllegalArgumentException.
            val raw = prefs[WALLPAPER_TARGET] ?: WallpaperTarget.BOTH.name
            WallpaperTarget.entries.firstOrNull { it.name == raw } ?: WallpaperTarget.BOTH
        }

    override suspend fun setWallpaperTarget(target: WallpaperTarget) {
        dataStore.edit { it[WALLPAPER_TARGET] = target.name }
    }

    override fun isTutorialSeen(): Flow<Boolean> =
        dataStore.data.map { it[TUTORIAL_SEEN] ?: false }

    override suspend fun setTutorialSeen(seen: Boolean) {
        dataStore.edit { it[TUTORIAL_SEEN] = seen }
    }

    override fun getLastLandmarkId(): Flow<String?> =
        dataStore.data.map { it[LAST_LANDMARK_ID] }

    override suspend fun setLastLandmarkId(id: String) {
        dataStore.edit { it[LAST_LANDMARK_ID] = id }
    }

    override fun isAutoLightPresetEnabled(): Flow<Boolean> =
        dataStore.data.map { it[AUTO_LIGHT_PRESET] ?: true }

    override suspend fun setAutoLightPresetEnabled(enabled: Boolean) {
        dataStore.edit { it[AUTO_LIGHT_PRESET] = enabled }
    }

    override fun getManualLightPreset(): Flow<LightPreset> =
        dataStore.data.map { prefs ->
            // SEC-P2-002: same safe-parse pattern — avoids IllegalArgumentException on corruption.
            val raw = prefs[MANUAL_LIGHT_PRESET] ?: LightPreset.DAY.name
            LightPreset.entries.firstOrNull { it.name == raw } ?: LightPreset.DAY
        }

    override suspend fun setManualLightPreset(preset: LightPreset) {
        dataStore.edit { it[MANUAL_LIGHT_PRESET] = preset.name }
    }

    override fun isShow3dLandmarksEnabled(): Flow<Boolean> =
        dataStore.data.map { it[SHOW_3D_LANDMARKS] ?: true }

    override suspend fun setShow3dLandmarksEnabled(enabled: Boolean) {
        dataStore.edit { it[SHOW_3D_LANDMARKS] = enabled }
    }

    override fun isShow3dBuildingsEnabled(): Flow<Boolean> =
        dataStore.data.map { it[SHOW_3D_BUILDINGS] ?: true }

    override suspend fun setShow3dBuildingsEnabled(enabled: Boolean) {
        dataStore.edit { it[SHOW_3D_BUILDINGS] = enabled }
    }

    override fun isAutoHideControlsEnabled(): Flow<Boolean> =
        dataStore.data.map { it[AUTO_HIDE_CONTROLS] ?: true }

    override suspend fun setAutoHideControlsEnabled(enabled: Boolean) {
        dataStore.edit { it[AUTO_HIDE_CONTROLS] = enabled }
    }

    override fun isShowPlaceLabelsEnabled(): Flow<Boolean> =
        dataStore.data.map { it[SHOW_PLACE_LABELS] ?: false }

    override suspend fun setShowPlaceLabelsEnabled(enabled: Boolean) {
        dataStore.edit { it[SHOW_PLACE_LABELS] = enabled }
    }

    override fun isShowRoadLabelsEnabled(): Flow<Boolean> =
        dataStore.data.map { it[SHOW_ROAD_LABELS] ?: false }

    override suspend fun setShowRoadLabelsEnabled(enabled: Boolean) {
        dataStore.edit { it[SHOW_ROAD_LABELS] = enabled }
    }

    override fun isShowPoiLabelsEnabled(): Flow<Boolean> =
        dataStore.data.map { it[SHOW_POI_LABELS] ?: false }

    override suspend fun setShowPoiLabelsEnabled(enabled: Boolean) {
        dataStore.edit { it[SHOW_POI_LABELS] = enabled }
    }

    override fun isShowTransitLabelsEnabled(): Flow<Boolean> =
        dataStore.data.map { it[SHOW_TRANSIT_LABELS] ?: false }

    override suspend fun setShowTransitLabelsEnabled(enabled: Boolean) {
        dataStore.edit { it[SHOW_TRANSIT_LABELS] = enabled }
    }
}
