package io.dev.mapaper.domain.usecase.lightpreset

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.repository.SettingsRepository
import javax.inject.Inject

// v1.0: LightPreset is purely time-driven. No manual override is persisted.
// Reserved for future settings extension (Phase 5+ enhancement scope).
class SetLightPresetUseCase @Inject constructor(
    @Suppress("UNUSED_PARAMETER") private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(preset: LightPreset) {
        // no-op at v1.0
    }
}
