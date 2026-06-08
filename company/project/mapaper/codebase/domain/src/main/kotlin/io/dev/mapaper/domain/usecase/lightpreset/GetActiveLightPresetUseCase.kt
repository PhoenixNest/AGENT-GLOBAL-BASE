package io.dev.mapaper.domain.usecase.lightpreset

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.service.LightPresetSelector
import javax.inject.Inject

class GetActiveLightPresetUseCase @Inject constructor(
    private val selector: LightPresetSelector,
) {
    operator fun invoke(): LightPreset = selector.selectPreset()
}
