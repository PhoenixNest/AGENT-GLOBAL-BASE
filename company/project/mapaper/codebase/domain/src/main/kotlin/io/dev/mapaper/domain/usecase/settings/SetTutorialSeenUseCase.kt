package io.dev.mapaper.domain.usecase.settings

import io.dev.mapaper.domain.repository.SettingsRepository
import javax.inject.Inject

class SetTutorialSeenUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(seen: Boolean) = settingsRepository.setTutorialSeen(seen)
}
