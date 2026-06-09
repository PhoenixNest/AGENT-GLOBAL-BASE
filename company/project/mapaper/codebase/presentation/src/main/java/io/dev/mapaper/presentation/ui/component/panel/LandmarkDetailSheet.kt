package io.dev.mapaper.presentation.ui.component.panel

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.domain.model.CameraMode
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LandmarkType
import io.dev.mapaper.presentation.R
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.OnAmberBronze
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.theme.SurfaceS2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Detail sheet for a single landmark — thumbnail header, title, brief, metadata rows,
 * UNESCO badge, and "Navigate Here" button (IDS §5.6, phase 3 DF-018).
 */
@OptIn(ExperimentalMaterial3Api::class)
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceS1,
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // Thumbnail header
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(SurfaceS2),
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(16.dp))

                Text(
                    text = landmark.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = ContentPrimary,
                )
                Text(
                    text = "${landmark.city}, ${landmark.country}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ContentSecondary,
                )

                landmark.yearBuilt?.let { year ->
                    Spacer(Modifier.height(12.dp))
                    DetailMetaRow(
                        label = stringResource(R.string.panel_landmark_detail_year_built),
                        value = year.toString(),
                    )
                }

                landmark.brief?.let { brief ->
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = brief,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ContentSecondary,
                    )
                }

                val hasMetadata = landmark.architect != null ||
                    landmark.height != null ||
                    landmark.visitorsPerYear != null
                if (hasMetadata) {
                    Spacer(Modifier.height(12.dp))

                    landmark.architect?.let { architect ->
                        DetailMetaRow(
                            label = stringResource(R.string.panel_landmark_detail_architect),
                            value = architect,
                        )
                    }
                    landmark.height?.let { height ->
                        DetailMetaRow(
                            label = stringResource(R.string.panel_landmark_detail_height_m),
                            value = "%.0f".format(height),
                        )
                    }
                    landmark.visitorsPerYear?.let { visitors ->
                        DetailMetaRow(
                            label = stringResource(R.string.panel_landmark_detail_visitors),
                            value = "%,.0f".format(visitors),
                        )
                    }
                }

                if (landmark.unescoSite) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.panel_landmark_detail_unesco),
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberBronze,
                    )
                }

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { onNavigateToLandmark(landmark) },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberBronze),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                ) {
                    Text(
                        text = stringResource(R.string.panel_landmark_navigate_action),
                        color = OnAmberBronze,
                    )
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun DetailMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ContentSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = ContentPrimary,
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
    height = 330.0, visitorsPerYear = 7_000_000.0, unescoSite = true,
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
