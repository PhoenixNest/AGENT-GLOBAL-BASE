package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.repository.SettingsRepository
import javax.inject.Inject

class SetTelemetryConsentUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = settingsRepository.setTelemetryEnabled(enabled)
}
