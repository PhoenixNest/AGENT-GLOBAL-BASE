package io.dev.mapaper.domain.usecase.lightpreset

import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.service.LightPresetSelector
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ScheduleLightPresetPollingUseCase @Inject constructor(
    private val selector: LightPresetSelector,
) {
    // Emits the current preset immediately, then re-emits every 60 seconds (ADR-002, R1)
    operator fun invoke(): Flow<LightPreset> = flow {
        while (true) {
            emit(selector.selectPreset())
            delay(60_000L)
        }
    }
}
