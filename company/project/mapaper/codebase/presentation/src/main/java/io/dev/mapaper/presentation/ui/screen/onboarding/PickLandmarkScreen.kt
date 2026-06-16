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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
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
import io.dev.mapaper.presentation.theme.GoogleSans
import io.dev.mapaper.presentation.ui.util.countryDisplayName
import io.dev.mapaper.presentation.ui.util.isExpanded
import io.dev.mapaper.presentation.ui.util.landmarkGradient
import io.dev.mapaper.presentation.ui.util.rememberWindowWidthClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Onboarding Screen 3 — Pick a Landmark.
 *
 * Displays the curated onboarding landmarks: a 3-column grid on phones and a 4-column grid capped
 * at 960dp on large screens, mirroring the prototype `.landmark-grid` + its `@media (min-width:
 * 840px)` override. Each tile uses the bundled line-art thumbnail (or the [landmarkGradient]
 * fallback swatch) with the English name + city overlaid.
 *
 * Tapping a tile selects it (amber border + check badge + 0.96 scale). Selecting a landmark is
 * mandatory: "Start Exploring" stays disabled until a tile is chosen.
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
    val expanded = rememberWindowWidthClass().isExpanded
    val density = LocalDensity.current
    // Header/footer heights are measured so the grid's first/last rows can be inset beneath the
    // gradient panels — the cards then scroll *under* the masks instead of meeting a hard seam.
    var headerHeightPx by remember { mutableIntStateOf(0) }
    var footerHeightPx by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep),
    ) {
        if (isLoading) {
            // Landmark data is loading from assets/landmarks.json
            CircularProgressIndicator(
                color = AmberBronze,
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            // Full-bleed scrolling grid: 3 columns on phones, 4 columns capped at 960dp and centered
            // on large screens (prototype `.landmark-grid` + its `@media (min-width: 840px)` rule).
            // contentPadding insets the first/last rows below the header / above the footer so the
            // cards dissolve under the gradient masks (issue 2).
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (expanded) 4 else 3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = with(density) { headerHeightPx.toDp() } + 8.dp,
                    bottom = with(density) { footerHeightPx.toDp() } + 8.dp,
                ),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxSize()
                    .widthIn(max = 960.dp),
            ) {
                items(heroLandmarks.take(9), key = { it.id }) { landmark ->
                    LandmarkHeroTile(
                        landmark = landmark,
                        isSelected = landmark.id == selectedLandmarkId,
                        onTap = { onTileTap(landmark.id) },
                        modifier = Modifier.testTag("onboarding_landmark_${landmark.id}"),
                    )
                }
            }
        }

        // ── Top title panel + gradient mask (issue 2) ──
        // Deep-charcoal behind the title fading to transparent at its lower edge so cards dissolve
        // smoothly as they scroll up underneath. The mask is full-bleed into the status-bar area;
        // the content is held below it with statusBarsPadding (edge-to-edge correctness).
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { headerHeightPx = it.height }
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to BgDeep,
                            0.65f to BgDeep,
                            1.00f to Color.Transparent,
                        ),
                    ),
                )
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top navigation — back arrow left; no skip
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

            Spacer(Modifier.height(4.dp))

            // Hero headline — Bonheur Royale display script, matching the prototype nameplate.
            Text(
                text = stringResource(R.string.onboarding_pick_title),
                style = MaterialTheme.typography.displayMedium,
                color = ContentPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(6.dp))

            // Sub-copy
            Text(
                text = stringResource(R.string.onboarding_pick_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = ContentSecondary,
                textAlign = TextAlign.Center,
            )
        }

        // ── Bottom confirmation panel + gradient mask (issue 2) ──
        // Transparent at the top fading into solid deep-charcoal so the grid melts into the CTA
        // panel; full-bleed into the nav-bar area with navigationBarsPadding holding the content.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { footerHeightPx = it.height }
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Transparent,
                            0.35f to BgDeep,
                            1.00f to BgDeep,
                        ),
                    ),
                )
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Mapbox attribution — static text above the CTA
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
        }
    }
}

/**
 * Individual 3:4 landmark hero tile. Shows the bundled line-art thumbnail when one exists,
 * falling back to the deterministic [landmarkGradient] swatch otherwise, with the English name +
 * city overlaid bottom-left and an AmberBronze ring + check badge + 0.96 scale when selected.
 */
@Composable
private fun LandmarkHeroTile(
    landmark: Landmark,
    isSelected: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Prototype `.lm-card.selected { transform: scale(0.96) }` — the chosen tile shrinks slightly.
    // The previous build scaled UP (1.04), which pushed the bordered tile past its grid cell and
    // overflowed onto its neighbours (Party A issue 1). Scaling down keeps it inside the cell.
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 0.96f else 1.0f,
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
        modifier = modifier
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

        // Full-height legibility scrim — prototype `.lm-card-overlay`
        // (linear-gradient to top: black 0.85 → 0.2 → transparent).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.5f to Color.Black.copy(alpha = 0.2f),
                            1.0f to Color.Black.copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )

        // English name + city, bottom-left — prototype `.lm-card-name` / `.lm-card-city`.
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = landmark.nameEn,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = landmark.city,
                fontFamily = GoogleSans,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Selected check badge, top-right — prototype `.lm-card-check`.
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(AmberBronze),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = BgDeep,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}
