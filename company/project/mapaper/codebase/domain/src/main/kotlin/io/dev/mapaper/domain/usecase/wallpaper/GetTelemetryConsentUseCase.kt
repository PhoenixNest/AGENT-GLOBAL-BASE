package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTelemetryConsentUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<Boolean> = settingsRepository.isTelemetryEnabled()
}
