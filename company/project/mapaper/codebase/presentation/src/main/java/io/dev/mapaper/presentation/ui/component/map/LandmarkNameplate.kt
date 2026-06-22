package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.ui.state.toEmoji
import io.dev.mapaper.presentation.ui.util.countryDisplayName
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Top-left canvas overlay: landmark name (displayLarge), and horizontal meta row containing
 * city/country subtitle (bodyMedium), dynamic cardinal coordinates in AmberBronze,
 * and the glass-morphic light preset status badge.
 * Always shown on the immersive canvas (prototype `.full-nameplate { opacity: 1 }`); [visible] is
 * cleared only during the wallpaper capture so the nameplate never bakes into the saved image.
 * Tapping the nameplate opens the LandmarkDetailSheet (wired in MapScreen).
 */
@Composable
fun LandmarkNameplate(
    landmark: Landmark,
    visible: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    lightPreset: LightPreset = LightPreset.DAY,
    endInset: Dp = 0.dp,
) {
    val density = LocalDensity.current
    // Prototype nameplate text-shadows (.nameplate-name/-city/-facts) keep the text legible on both
    // bright (day-preset) and dark maps. Without them the near-white name vanished on bright scenes.
    val nameShadow = Shadow(
        color = Color.Black.copy(alpha = 0.8f),
        offset = Offset(0f, with(density) { 2.dp.toPx() }),
        blurRadius = with(density) { 20.dp.toPx() },
    )
    val metaShadow = Shadow(
        color = Color.Black.copy(alpha = 0.9f),
        offset = Offset(0f, with(density) { 1.dp.toPx() }),
        blurRadius = with(density) { 10.dp.toPx() },
    )
    val factsShadow = Shadow(
        color = Color.Black.copy(alpha = 0.9f),
        offset = Offset(0f, with(density) { 1.dp.toPx() }),
        blurRadius = with(density) { 8.dp.toPx() },
    )
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        val nameplateCD = "${landmark.nameEn}, ${countryDisplayName(landmark.country)}"
        Column(
            // `endInset` bounds the nameplate's width so it clears the right control rail on the
            // foldable inner screen (384px end inset @840dp, 424px @1200dp).
            modifier = Modifier
                .padding(start = 20.dp, top = 56.dp, end = endInset)
                .semantics {
                    contentDescription = nameplateCD
                    role = Role.Button
                }
                .clickable(onClick = onTap),
        ) {
            Text(
                text = landmark.nameEn,
                style = MaterialTheme.typography.displayLarge.copy(shadow = nameShadow),
                color = MaterialTheme.colorScheme.onSurface,
            )
            
            // Horizontal metadata row — matches Web Prototype's .nameplate-meta layout
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Text(
                    text = "${landmark.city}, ${countryDisplayName(landmark.country)}",
                    style = MaterialTheme.typography.bodyMedium.copy(shadow = metaShadow),
                    color = ContentSecondary,
                )
                Text(
                    text = formatCoordinates(landmark.lat, landmark.lng),
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberBronze,
                )
                
                // Nameplate light preset badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AmberBronze.copy(alpha = 0.15f))
                        .border(1.dp, AmberBronze.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = lightPreset.toEmoji(),
                        style = MaterialTheme.typography.labelSmall.copy(shadow = metaShadow),
                    )
                    Text(
                        text = lightPreset.name,
                        style = MaterialTheme.typography.labelSmall.copy(shadow = metaShadow),
                        color = AmberBronze,
                    )
                }
            }

            // Fact line: Est. {year} + optional UNESCO + Details affordance
            if (landmark.yearBuilt != null || landmark.unescoSite || landmark.architect != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    landmark.yearBuilt?.let { yr ->
                        val yearLabel = if (yr < 0) "${kotlin.math.abs(yr)} BC" else yr.toString()
                        Text(
                            text = stringResource(R.string.map_nameplate_est_format, yearLabel),
                            style = MaterialTheme.typography.labelSmall.copy(shadow = factsShadow),
                            color = ContentSecondary,
                        )
                    }
                    if (landmark.unescoSite) {
                        Text(
                            text = stringResource(R.string.panel_landmark_detail_heritage_value),
                            style = MaterialTheme.typography.labelSmall.copy(shadow = factsShadow),
                            color = AmberBronze.copy(alpha = 0.75f),
                        )
                    }
                    val detailsCD = stringResource(R.string.map_nameplate_details_button_cd)
                    Text(
                        text = stringResource(R.string.map_nameplate_details_action),
                        style = MaterialTheme.typography.labelSmall.copy(shadow = factsShadow),
                        color = AmberBronze,
                        modifier = Modifier
                            .semantics {
                                contentDescription = detailsCD
                                role = Role.Button
                            }
                            .clickable(onClick = onTap),
                    )
                }
            }
        }
    }
}

private fun formatCoordinates(lat: Double, lng: Double): String {
    val latDirection = if (lat >= 0) "N" else "S"
    val lngDirection = if (lng >= 0) "E" else "W"
    return "%.4f° %s, %.4f° %s".format(java.util.Locale.US, Math.abs(lat), latDirection, Math.abs(lng), lngDirection)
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
            visible = true,
            onTap = {},
            lightPreset = LightPreset.DUSK,
        )
    }
}
