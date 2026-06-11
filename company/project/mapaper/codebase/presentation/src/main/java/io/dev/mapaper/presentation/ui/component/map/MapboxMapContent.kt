package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mapbox.bindgen.Value
import com.mapbox.geojson.Point
import com.mapbox.maps.dsl.cameraOptions
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.attribution.attribution
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.ui.state.MapUiState
import io.dev.mapaper.presentation.ui.state.SettingsUiState

/**
 * Isolates all Mapbox SDK interaction from MapScreen business logic (ADR-002).
 * Applies map style config for 3D objects + labels from SettingsUiState (DF-010).
 * Passes isChromeVisible to chrome-gate the nameplate overlay (DF-022).
 */
@Composable
fun MapboxMapContent(
    mapUiState: MapUiState,
    settingsUiState: SettingsUiState,
    isChromeVisible: Boolean,
    onMapReady: () -> Unit,
    onMapTap: () -> Unit,
    onLandmarkSelected: (Landmark) -> Unit,
    onNameplateTap: () -> Unit,
    modifier: Modifier = Modifier,
    nameplateEndInset: Dp = 0.dp,
) {
    val viewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(0.0, 20.0))
            zoom(1.5)
            pitch(0.0)
            bearing(0.0)
        }
    }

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
            scaleBar = {},
            compass = {},
            logo = {},
            attribution = {},
        ) {
            LightingEffect(lightPreset = mapUiState.lightPreset)

            // DF-010: Apply 3D object visibility — landmarks + buildings share show3dObjects
            MapEffect(settingsUiState.show3dLandmarks, settingsUiState.show3dBuildings) { mapView ->
                mapView.getMapboxMap().getStyle { style ->
                    val show3d = settingsUiState.show3dLandmarks || settingsUiState.show3dBuildings
                    style.setStyleImportConfigProperty("basemap", "show3dObjects", Value.valueOf(show3d))
                }
            }

            // DF-010: Apply map label settings independently
            MapEffect(settingsUiState.showPlaceLabels) { mapView ->
                mapView.getMapboxMap().getStyle { style ->
                    style.setStyleImportConfigProperty("basemap", "showPlaceLabels", Value.valueOf(settingsUiState.showPlaceLabels))
                }
            }
            MapEffect(settingsUiState.showRoadLabels) { mapView ->
                mapView.getMapboxMap().getStyle { style ->
                    style.setStyleImportConfigProperty("basemap", "showRoadLabels", Value.valueOf(settingsUiState.showRoadLabels))
                }
            }
            MapEffect(settingsUiState.showPoiLabels) { mapView ->
                mapView.getMapboxMap().getStyle { style ->
                    style.setStyleImportConfigProperty("basemap", "showPointOfInterestLabels", Value.valueOf(settingsUiState.showPoiLabels))
                }
            }
            MapEffect(settingsUiState.showTransitLabels) { mapView ->
                mapView.getMapboxMap().getStyle { style ->
                    style.setStyleImportConfigProperty("basemap", "showTransitLabels", Value.valueOf(settingsUiState.showTransitLabels))
                }
            }

            // Apply user's telemetry consent to the Mapbox SDK (CTO-09 resolution, SRD SR-015).
            // runCatching absorbs a transient NPE thrown inside AttributionUtils.getAttribution()
            // when the attribution plugin hasn't finished initializing on first composition.
            // The DataStore default is already false (opt-out), so any transient failure is safe;
            // the MapEffect re-fires on the next telemetryEnabled state change to converge.
            MapEffect(settingsUiState.telemetryEnabled) { mapView ->
                runCatching {
                    mapView.attribution.getMapAttributionDelegate()
                        ?.telemetry()
                        ?.setUserTelemetryRequestState(settingsUiState.telemetryEnabled)
                }
            }
        }

        // Nameplate chrome-gated via LandmarkNameplate's own AnimatedVisibility (DF-022)
        mapUiState.currentLandmark?.let { landmark ->
            LandmarkNameplate(
                landmark = landmark,
                isChromeVisible = isChromeVisible,
                onTap = onNameplateTap,
                lightPreset = mapUiState.lightPreset,
                endInset = nameplateEndInset,
            )
        }
    }

    LaunchedEffect(Unit) { onMapReady() }
}
