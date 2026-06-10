package io.dev.mapaper.presentation.ui.screen.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BgDeep
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS2

/**
 * Onboarding Screen 2 — Features Overview (IDS §6 Screen 2, Cartographic Luxe v2.0).
 *
 * Dark background with an eyebrow tag, a hero headline, and three feature rows:
 * landmarks · live lighting · cinematic filters — each with a large emoji icon,
 * a bold title, and a two-line description. "Choose Your First Landmark" advances to
 * Screen 3; "Skip" goes directly there; a back arrow returns to Screen 1.
 */
@Composable
fun FeaturesScreen(
    onChooseLandmark: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(20.dp))

        // Top navigation row — back arrow left, skip right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.onboarding_back_cd),
                    tint = ContentSecondary,
                )
            }
            TextButton(onClick = onSkip) {
                Text(
                    text = stringResource(R.string.onboarding_skip),
                    style = MaterialTheme.typography.labelMedium,
                    color = ContentSecondary,
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Eyebrow — small all-caps tag above headline (IDS §6 Screen 2 "What you'll get")
        Text(
            text = stringResource(R.string.onboarding_features_eyebrow).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = AmberBronze,
            letterSpacing = 2.sp,
        )

        Spacer(Modifier.height(10.dp))

        // Section headline (IDS type-hero, Google Sans Flex 700)
        Text(
            text = stringResource(R.string.onboarding_features_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ContentPrimary,
        )

        Spacer(Modifier.height(32.dp))

        // Three feature items (IDS §6 Screen 2)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            FeatureRow(
                emoji = stringResource(R.string.onboarding_features_f1_icon),
                headline = stringResource(R.string.onboarding_features_f1_headline),
                body = stringResource(R.string.onboarding_features_f1_body),
            )
            FeatureRow(
                emoji = stringResource(R.string.onboarding_features_f2_icon),
                headline = stringResource(R.string.onboarding_features_f2_headline),
                body = stringResource(R.string.onboarding_features_f2_body),
            )
            FeatureRow(
                emoji = stringResource(R.string.onboarding_features_f3_icon),
                headline = stringResource(R.string.onboarding_features_f3_headline),
                body = stringResource(R.string.onboarding_features_f3_body),
            )
        }

        Spacer(Modifier.weight(1f))

        // Primary CTA
        Button(
            onClick = onChooseLandmark,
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
                text = stringResource(R.string.onboarding_features_cta),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                fontSize = 14.sp,
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

/**
 * Single feature item row: large emoji glyph + title + two-line description,
 * displayed in a rounded surface card matching the Cartographic Luxe surface language.
 */
@Composable
private fun FeatureRow(
    emoji: String,
    headline: String,
    body: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceS2, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Large emoji icon (IDS §6 Screen 2 — "Large icon" per feature item spec)
        Text(
            text = emoji,
            fontSize = 32.sp,
            modifier = Modifier.size(48.dp),
        )

        Spacer(Modifier.width(16.dp))

        Column {
            Text(
                text = headline,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = ContentPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = ContentSecondary,
            )
        }
    }
}
