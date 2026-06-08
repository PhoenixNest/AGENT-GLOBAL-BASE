package io.dev.mapaper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import io.dev.mapaper.data.di.DataModule.ONBOARDING_COMPLETED
import io.dev.mapaper.data.di.DataModule.TELEMETRY_ENABLED
import io.dev.mapaper.data.di.DataModule.WALLPAPER_TARGET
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
        dataStore.data.map { it[TELEMETRY_ENABLED] ?: true } // default: opt-in per ADR-008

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
            WallpaperTarget.valueOf(prefs[WALLPAPER_TARGET] ?: WallpaperTarget.HOME.name)
        }

    override suspend fun setWallpaperTarget(target: WallpaperTarget) {
        dataStore.edit { it[WALLPAPER_TARGET] = target.name }
    }
}
