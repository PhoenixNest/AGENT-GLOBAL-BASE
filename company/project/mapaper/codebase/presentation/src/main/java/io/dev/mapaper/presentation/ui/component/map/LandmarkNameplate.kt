package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentSecondary
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Top-left canvas overlay: landmark name (displayLarge), city/country subtitle (bodyMedium),
 * decimal-degree coordinates in AmberBronze (DF-020).
 * Chrome-gated via AnimatedVisibility (DF-022) — invisible when controls are hidden.
 * Tapping the nameplate opens the LandmarkDetailSheet (wired in MapScreen).
 */
@Composable
fun LandmarkNameplate(
    landmark: Landmark,
    isChromeVisible: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = isChromeVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .padding(start = 20.dp, top = 56.dp)
                .clickable(onClick = onTap),
        ) {
            Text(
                text = landmark.name,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${landmark.city}, ${landmark.country}",
                style = MaterialTheme.typography.bodyMedium,
                color = ContentSecondary,
            )
            Text(
                text = stringResource(R.string.map_nameplate_coordinates_format, landmark.lat, landmark.lng),
                style = MaterialTheme.typography.labelSmall,
                color = AmberBronze,
            )
        }
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

private fun previewLandmark() = Landmark(
    id = "CL-001", nameEn = "Eiffel Tower", name = "Tour Eiffel",
    type = LandmarkType.country, country = "France", city = "Paris",
    lat = 48.8584, lng = 2.2945, zoom = 16.0, pitch = 60.0, bearing = 0.0,
    cameraMode = CameraMode.outdoor, featured = true,
)

@Preview(name = "LandmarkNameplate", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewLandmarkNameplate() {
    MapaperTheme {
        LandmarkNameplate(
            landmark = previewLandmark(),
            isChromeVisible = true,
            onTap = {},
        )
    }
}
