package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.mapbox.geojson.Point
import com.mapbox.maps.dsl.cameraOptions
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.ui.state.MapUiState

/**
 * Isolates all direct Mapbox SDK interaction from MapScreen business logic (ADR-002).
 * Handles camera flyTo animation and the landmark nameplate overlay.
 */
@Composable
fun MapboxMapContent(
    mapUiState: MapUiState,
    onMapReady: () -> Unit,
    onMapTap: () -> Unit,
    onLandmarkSelected: (Landmark) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(0.0, 20.0))
            zoom(1.5)
            pitch(0.0)
            bearing(0.0)
        }
    }

    // Fly to landmark when currentLandmark changes — animation duration ≤ 2 s (R3)
    LaunchedEffect(mapUiState.currentLandmark) {
        mapUiState.currentLandmark?.let { landmark ->
            viewportState.flyTo(
                cameraOptions {
                    center(Point.fromLngLat(landmark.lng, landmark.lat))
                    zoom(landmark.zoom)
                    pitch(landmark.pitch)
                    bearing(landmark.bearing)
                },
                MapAnimationOptions.mapAnimationOptions { duration(2_000L) },
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            mapViewportState = viewportState,
            onMapClickListener = { onMapTap(); true },
        ) {
            LightingEffect(lightPreset = mapUiState.lightPreset)
        }

        // Nameplate overlay positioned atop the map canvas (IDS v1.1 §3.1)
        mapUiState.currentLandmark?.let { landmark ->
            LandmarkNameplate(landmark = landmark)
        }
    }

    // Signal readiness once the composition is committed
    LaunchedEffect(Unit) { onMapReady() }
}
