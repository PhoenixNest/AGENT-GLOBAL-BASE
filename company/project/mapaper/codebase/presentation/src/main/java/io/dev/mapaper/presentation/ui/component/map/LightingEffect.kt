package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.runtime.Composable
import com.mapbox.bindgen.Value
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMapScope
import io.dev.mapaper.domain.model.LightPreset

/**
 * Applies the Mapbox Standard style light preset via setStyleImportConfigProperty.
 * MapEffect in the Compose extension provides MapView; getMapboxMap() exposes the SDK entry point.
 * In SDK 11.x, the Standard style is a named import ("basemap") and "lightPreset" is its config key.
 * MapEffect re-runs whenever lightPreset changes (ScheduleLightPresetPollingUseCase, 60 s tick).
 */
@Composable
fun MapboxMapScope.LightingEffect(lightPreset: LightPreset) {
    MapEffect(lightPreset) { mapView ->
        val presetKey = when (lightPreset) {
            LightPreset.DAWN  -> "dawn"
            LightPreset.DAY   -> "day"
            LightPreset.DUSK  -> "dusk"
            LightPreset.NIGHT -> "night"
        }
        mapView.getMapboxMap().getStyle { style ->
            style.setStyleImportConfigProperty("basemap", "lightPreset", Value.valueOf(presetKey))
        }
    }
}
