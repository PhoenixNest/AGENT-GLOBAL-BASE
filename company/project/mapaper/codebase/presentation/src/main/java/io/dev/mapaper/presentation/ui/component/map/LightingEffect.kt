package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.runtime.Composable
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMapScope
import com.mapbox.maps.extension.style.light.generated.setLight
import io.dev.mapaper.domain.model.LightPreset

/**
 * Applies the Mapbox Standard light preset to the active style via MapEffect.
 * Preset key strings are the stable Mapbox API identifiers for the Standard style.
 * MapEffect re-runs whenever lightPreset changes (60 s polling from ScheduleLightPresetPollingUseCase).
 */
@Composable
fun MapboxMapScope.LightingEffect(lightPreset: LightPreset) {
    MapEffect(lightPreset) { map ->
        val presetKey = when (lightPreset) {
            LightPreset.DAWN  -> "dawn"
            LightPreset.DAY   -> "day"
            LightPreset.DUSK  -> "dusk"
            LightPreset.NIGHT -> "night"
        }
        map.style?.setLight {
            properties { lightPreset(presetKey) }
        }
    }
}
