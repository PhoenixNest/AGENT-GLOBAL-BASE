package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.WallpaperTarget
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun isTelemetryEnabled(): Flow<Boolean>
    suspend fun setTelemetryEnabled(enabled: Boolean)
    fun isOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)
    fun getWallpaperTarget(): Flow<WallpaperTarget>
    suspend fun setWallpaperTarget(target: WallpaperTarget)
}
