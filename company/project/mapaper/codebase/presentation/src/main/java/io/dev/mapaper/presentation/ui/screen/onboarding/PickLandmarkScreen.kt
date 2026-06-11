package io.dev.mapaper.presentation.ui.screen.onboarding

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BgDeep
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.ui.util.countryDisplayName
import io.dev.mapaper.presentation.ui.util.landmarkGradient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Onboarding Screen 3 — Pick a Landmark.
 *
 * Displays a 3×3 grid of the curated onboarding landmarks. Each tile uses the
 * [landmarkGradient] deterministic swatch as a background, with the landmark name overlaid.
 *
 * Tapping a tile selects it (amber border + 1.04 scale). Selecting a landmark is mandatory:
 * "Start Exploring" stays disabled until a tile is chosen.
 */
@Composable
fun PickLandmarkScreen(
    heroLandmarks: List<Landmark>,
    selectedLandmarkId: String?,
    isLoading: Boolean,
    onTileTap: (String) -> Unit,
    onStartExploring: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(20.dp))

        // Top navigation — back arrow left; no skip (IDS §6 Screen 3)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.onboarding_back_cd),
                    tint = ContentSecondary,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Hero headline — Bonheur Royale display script, matching the prototype nameplate.
        Text(
            text = stringResource(R.string.onboarding_pick_title),
            style = MaterialTheme.typography.displayMedium,
            color = ContentPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        // Sub-copy (IDS type-onboard — mp-c2)
        Text(
            text = stringResource(R.string.onboarding_pick_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = ContentSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(20.dp))

        if (isLoading) {
            // Landmark data is loading from assets/landmarks.json
            CircularProgressIndicator(
                color = AmberBronze,
                modifier = Modifier.padding(32.dp),
            )
        } else {
            // 3-column grid of the curated onboarding landmarks (3×3 on phones).
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                items(heroLandmarks.take(9), key = { it.id }) { landmark ->
                    LandmarkHeroTile(
                        landmark = landmark,
                        isSelected = landmark.id == selectedLandmarkId,
                        onTap = { onTileTap(landmark.id) },
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Mapbox attribution — static text below grid (PRD CTO-06, IDS §6 Screen 3)
        Text(
            text = stringResource(R.string.onboarding_pick_attribution),
            style = MaterialTheme.typography.labelSmall,
            color = ContentDisabled,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(12.dp))

        // Start Exploring — disabled until the user selects a landmark, so the choice is mandatory.
        Button(
            onClick = onStartExploring,
            enabled = selectedLandmarkId != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberBronze,
                contentColor = BgDeep,
            ),
        ) {
            Text(
                text = stringResource(R.string.onboarding_pick_cta),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                fontSize = 14.sp,
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

/**
 * Individual 3:4 landmark hero tile. Shows the bundled line-art thumbnail when one exists,
 * falling back to the deterministic [landmarkGradient] swatch otherwise, with the landmark name
 * overlaid at the bottom and an AmberBronze ring + 1.04 scale when selected.
 */
@Composable
private fun LandmarkHeroTile(
    landmark: Landmark,
    isSelected: Boolean,
    onTap: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.04f else 1.0f,
        label = "tile-scale",
    )

    // Load the landmark thumbnail off the main thread; missing art leaves the gradient showing.
    val context = LocalContext.current
    val thumbnail by produceState<android.graphics.Bitmap?>(null, landmark.id) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("images/${landmark.id}.png").use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
        }
    }

    val tileCD = if (isSelected) {
        stringResource(R.string.onboarding_landmark_tile_selected, landmark.nameEn, countryDisplayName(landmark.country))
    } else {
        stringResource(R.string.onboarding_landmark_tile_description, landmark.nameEn, countryDisplayName(landmark.country))
    }
    Box(
        modifier = Modifier
            .aspectRatio(3f / 4f)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(landmarkGradient(landmark.id))
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, AmberBronze, RoundedCornerShape(16.dp))
                } else {
                    Modifier
                },
            )
            .semantics {
                contentDescription = tileCD
                role = Role.Button
            }
            .clickable(onClick = onTap),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Line-art thumbnail above the gradient swatch when the asset is bundled.
        thumbnail?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Bottom gradient scrim so name text is legible over any swatch or image.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.70f)),
                    ),
                ),
        )

        // Landmark name overlay — semibold white for legibility over the image/scrim.
        Text(
            text = landmark.name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
        )
    }
}
