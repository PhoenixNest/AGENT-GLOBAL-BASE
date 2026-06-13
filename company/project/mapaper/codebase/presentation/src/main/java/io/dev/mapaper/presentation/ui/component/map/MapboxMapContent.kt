package io.dev.mapaper.presentation.ui.component.map

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mapbox.bindgen.Value
import com.mapbox.geojson.Point
import com.mapbox.maps.dsl.cameraOptions
import com.mapbox.maps.extension.compose.ComposeMapInitOptions
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.attribution.attribution
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.ui.state.MapUiState
import io.dev.mapaper.presentation.ui.state.SettingsUiState

/**
 * Isolates all Mapbox SDK interaction from MapScreen business logic.
 * Applies map style config for 3D objects + labels from SettingsUiState.
 * The landmark nameplate stays visible on the immersive canvas and hides only during capture.
 */
@Composable
fun MapboxMapContent(
    mapUiState: MapUiState,
    settingsUiState: SettingsUiState,
    isSaving: Boolean,
    onMapReady: () -> Unit,
    onMapTap: () -> Unit,
    onLandmarkSelected: (Landmark) -> Unit,
    onNameplateTap: () -> Unit,
    modifier: Modifier = Modifier,
    nameplateEndInset: Dp = 0.dp,
    shaders: Map<FilterType, RuntimeShader> = emptyMap(),
    activeFilter: FilterType = FilterType.ORIGINAL,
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

    // Build the filter modifier for the map layer only — nameplate is outside this scope.
    val mapModifier = if (activeFilter != FilterType.ORIGINAL) {
        val shader = shaders[activeFilter]
        if (shader != null) {
            Modifier.fillMaxSize().graphicsLayer {
                if (activeFilter == FilterType.DRAMA ||
                    activeFilter == FilterType.TILT_SHIFT ||
                    activeFilter == FilterType.VIGNETTE
                ) {
                    try { shader.setFloatUniform("resolution", size.width, size.height) } catch (e: Exception) { /* resolution uniform missing */ }
                }
                renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "src").asComposeRenderEffect()
            }
        } else {
            Modifier.fillMaxSize()
        }
    } else {
        Modifier.fillMaxSize()
    }

    Box(modifier = modifier.fillMaxSize()) {
        MapboxMap(
            modifier = mapModifier,
            // TextureView mode is required for graphicsLayer { renderEffect } to capture the
            // Mapbox GL surface. The default SurfaceView renders in a separate compositing
            // surface that bypasses Compose's render node tree, making RenderEffect a no-op.
            composeMapInitOptions = ComposeMapInitOptions(
                pixelRatio = LocalDensity.current.density,
                textureView = true,
            ),
            mapViewportState = viewportState,
            onMapClickListener = { onMapTap(); true },
            scaleBar = {},
            compass = {},
            // Restore the native Mapbox logo + attribution (Mapbox ToS) in place of the prior
            // custom text chip. Both are hidden only during the PixelCopy wallpaper capture so
            // they never get baked into the exported wallpaper (SOW §6.1 / Q-WP-2). Logo() and
            // Attribution() are MapLogoScope / MapAttributionScope receiver functions.
            logo = { if (!isSaving) Logo() },
            attribution = { if (!isSaving) Attribution() },
        ) {
            LightingEffect(lightPreset = mapUiState.lightPreset)

            // Apply 3D object visibility — landmarks + buildings share show3dObjects
            MapEffect(settingsUiState.show3dLandmarks, settingsUiState.show3dBuildings) { mapView ->
                mapView.getMapboxMap().getStyle { style ->
                    val show3d = settingsUiState.show3dLandmarks || settingsUiState.show3dBuildings
                    style.setStyleImportConfigProperty("basemap", "show3dObjects", Value.valueOf(show3d))
                }
            }

            // Apply map label settings independently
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

            // Apply user's telemetry consent to the Mapbox SDK.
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

        // Full nameplate stays on the immersive canvas (prototype parity); hidden only during the
        // wallpaper capture so it is never baked into the saved image.
        mapUiState.currentLandmark?.let { landmark ->
            LandmarkNameplate(
                landmark = landmark,
                visible = !isSaving,
                onTap = onNameplateTap,
                lightPreset = mapUiState.lightPreset,
                endInset = nameplateEndInset,
            )
        }
    }

    LaunchedEffect(Unit) { onMapReady() }
}
