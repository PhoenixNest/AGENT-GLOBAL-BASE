package io.dev.mapaper.presentation.ui.component.panel

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.presentation.R
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.OnAmberBronze
import io.dev.mapaper.presentation.theme.SurfaceS2
import io.dev.mapaper.presentation.ui.component.common.ResponsiveSheet
import io.dev.mapaper.presentation.ui.util.countryDisplayName
import io.dev.mapaper.presentation.ui.util.formatMillions
import io.dev.mapaper.presentation.ui.util.landmarkGradient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Detail sheet for a single landmark. Layout matches the approved
 * prototype: cursive title + ✕ close → square hero → "City · Country · Est. {year}" mono caption
 * → brief → 2-column fact grid (Built / Architect / Height / Visitors / Heritage) → Navigate.
 * Compact bottom sheet on phones, left side-panel on the foldable inner screen via [ResponsiveSheet].
 */
@Composable
fun LandmarkDetailSheet(
    landmark: Landmark,
    onNavigateToLandmark: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap by produceState<android.graphics.Bitmap?>(null, landmark.id) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("images/${landmark.id}.png").use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
        }
    }

    ResponsiveSheet(
        title = landmark.name,
        closeContentDescription = stringResource(R.string.panel_landmark_detail_close),
        onDismiss = onDismiss,
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // English-name subtitle — shown only when it differs from the localized title
            if (landmark.nameEn.isNotBlank() && landmark.nameEn != landmark.name) {
                Text(
                    text = landmark.nameEn.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = ContentSecondary,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }

            // Square hero — image, or deterministic gradient fallback
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .then(
                        if (bitmap == null) Modifier.background(landmarkGradient(landmark.id)) else Modifier,
                    ),
            ) {
                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Location caption: "City · Country · Est. {year}"
            val estPart = landmark.yearBuilt?.let { yr ->
                val y = if (yr < 0) "${kotlin.math.abs(yr)} BC" else yr.toString()
                stringResource(R.string.map_nameplate_est_format, y)
            }
            val locationCaption = listOfNotNull(
                landmark.city,
                countryDisplayName(landmark.country),
                estPart,
            ).joinToString(" · ")
            Text(
                text = locationCaption,
                style = MaterialTheme.typography.labelSmall,
                color = ContentDisabled,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )

            landmark.brief?.let { brief ->
                Text(
                    text = brief,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ContentSecondary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }

            // 2-column fact grid
            val facts = buildList {
                landmark.yearBuilt?.let { yr ->
                    val y = if (yr < 0) "${kotlin.math.abs(yr)} BC" else yr.toString()
                    add(DetailFact(stringResource(R.string.panel_landmark_detail_year_built), y))
                }
                landmark.architect?.let { architect ->
                    add(DetailFact(stringResource(R.string.panel_landmark_detail_architect), architect))
                }
                landmark.height?.let { height ->
                    add(
                        DetailFact(
                            stringResource(R.string.panel_landmark_detail_height),
                            stringResource(R.string.panel_landmark_detail_height_value, "%.0f".format(height)),
                        ),
                    )
                }
                landmark.visitorsPerYear?.let { visitors ->
                    val resId = if (landmark.type == LandmarkType.transportation) {
                        R.string.panel_landmark_pax_format
                    } else {
                        R.string.panel_landmark_visitors_format
                    }
                    add(
                        DetailFact(
                            stringResource(R.string.panel_landmark_detail_visitors_label),
                            stringResource(resId, formatMillions(visitors)),
                        ),
                    )
                }
                if (landmark.unescoSite) {
                    add(
                        DetailFact(
                            stringResource(R.string.panel_landmark_detail_heritage_label),
                            stringResource(R.string.panel_landmark_detail_heritage_value),
                            highlight = true,
                        ),
                    )
                }
            }
            if (facts.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                DetailFactsGrid(
                    facts = facts,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { onNavigateToLandmark(landmark) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBronze),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(8.dp)),
            ) {
                Text(
                    text = stringResource(R.string.panel_landmark_navigate_action),
                    color = OnAmberBronze,
                )
            }
            landmark.wikiUrl?.takeIf { it.isNotBlank() }?.let { url ->
                val context = LocalContext.current
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    Text(
                        text = stringResource(R.string.panel_landmark_detail_wiki_button),
                        color = AmberBronze,
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

private data class DetailFact(val label: String, val value: String, val highlight: Boolean = false)

@Composable
private fun DetailFactsGrid(facts: List<DetailFact>, modifier: Modifier = Modifier) {
    // Hairline-fused 2-column grid: the 1dp gaps reveal the
    // border-colored container background between opaque s2 cells, with a rounded outer border.
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
            .background(BorderSubtle),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        facts.chunked(2).forEach { rowFacts ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                rowFacts.forEach { fact ->
                    DetailFactCell(
                        fact = fact,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                if (rowFacts.size == 1) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(SurfaceS2),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailFactCell(fact: DetailFact, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(SurfaceS2)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = fact.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = ContentDisabled,
            letterSpacing = 1.5.sp,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = fact.value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (fact.highlight) AmberBronze else ContentPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

private fun previewLandmark() = Landmark(
    id = "CL-001", nameEn = "Eiffel Tower", name = "Tour Eiffel",
    type = LandmarkType.country, country = "France", city = "Paris",
    lat = 48.8584, lng = 2.2945, zoom = 16.0, pitch = 60.0, bearing = 0.0,
    cameraMode = CameraMode.outdoor, featured = true,
    brief = "An iron lattice tower on the Champ de Mars, built 1887–1889.",
    yearBuilt = 1889, architect = "Gustave Eiffel",
    height = 330.0, visitorsPerYear = 7.0, unescoSite = true,
)

@Preview(name = "LandmarkDetailSheet", showBackground = true, widthDp = 390)
@Composable
private fun PreviewLandmarkDetailSheet() {
    MapaperTheme {
        LandmarkDetailSheet(
            landmark = previewLandmark(),
            onNavigateToLandmark = {},
            onDismiss = {},
        )
    }
}
