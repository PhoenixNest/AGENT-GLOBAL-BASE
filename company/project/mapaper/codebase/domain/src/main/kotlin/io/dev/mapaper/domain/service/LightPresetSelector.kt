package io.dev.mapaper.domain.service

import io.dev.mapaper.domain.model.LightPreset
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LightPresetSelector @Inject constructor() {

    fun selectPreset(
        localTime: LocalTime = LocalTime.now(ZoneId.systemDefault()),
    ): LightPreset = when (localTime.hour) {
        in 5..6 -> LightPreset.DAWN
        in 7..17 -> LightPreset.DAY
        in 18..19 -> LightPreset.DUSK
        else -> LightPreset.NIGHT
    }
}
