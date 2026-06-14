package io.dev.mapaper.presentation.ui.screen.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BgDeep
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary

/**
 * Onboarding Screen 1 — Welcome Splash (Cartographic Luxe v2.0).
 *
 * Full-bleed amber-to-deep-charcoal gradient hero with the MAPAPER wordmark centred in the
 * upper portion, a Roboto Mono sub-label, the tagline, a short sub-copy, and the primary
 * "Get Started" CTA. A "Skip" affordance in the top-right corner advances directly to
 * Screen 2 for returning users.
 */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onSkip: () -> Unit,
) {
    val heroCd = stringResource(R.string.onboarding_welcome_hero_cd)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { contentDescription = heroCd }
            .background(
                // Hero gradient: warm amber glow at top fading to deep charcoal
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to AmberBronze.copy(alpha = 0.30f),
                        0.40f to AmberBronze.copy(alpha = 0.08f),
                        1.00f to BgDeep,
                    ),
                ),
            )
            .background(BgDeep), // base layer ensures full opacity behind gradient
    ) {
        // Skip affordance — top-right, advances to Screen 2 without selecting a landmark
        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.onboarding_skip),
                style = MaterialTheme.typography.labelMedium,
                color = ContentSecondary,
            )
        }

        // Main content — vertically centred in the upper two-thirds of the screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(Modifier.weight(0.15f))

            // MAPAPER wordmark — Bonheur Royale cursive brand display (displayMedium in theme)
            Text(
                text = stringResource(R.string.onboarding_wordmark),
                style = MaterialTheme.typography.displayMedium,
                color = AmberBronze,
                textAlign = TextAlign.Center,
                letterSpacing = 4.sp,
            )

            Spacer(Modifier.height(12.dp))

            // Roboto Mono sub-label — metric breadcrumb mirroring the prototype
            Text(
                text = stringResource(R.string.onboarding_welcome_sublabel),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MaterialTheme.typography.bodySmall.fontFamily,
                color = ContentSecondary,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.weight(0.25f))

            // Tagline — two-part: primary text in ContentPrimary, italic closer in AmberBronze
            // (prototype two-color split: "The world's cities," white + "on your screen." amber italic)
            Text(
                text = stringResource(R.string.onboarding_welcome_tagline_part1),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ContentPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.onboarding_welcome_tagline_part2),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                color = AmberBronze,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(12.dp))

            // Sub-copy — two-line feature summary
            Text(
                text = stringResource(R.string.onboarding_welcome_subcopy),
                style = MaterialTheme.typography.bodyMedium,
                color = ContentSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.weight(0.30f))

            // Primary CTA
            Button(
                onClick = onGetStarted,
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
                    text = stringResource(R.string.onboarding_continue_action),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontSize = 14.sp,
                )
            }

            Spacer(Modifier.weight(0.08f))
        }
    }
}
