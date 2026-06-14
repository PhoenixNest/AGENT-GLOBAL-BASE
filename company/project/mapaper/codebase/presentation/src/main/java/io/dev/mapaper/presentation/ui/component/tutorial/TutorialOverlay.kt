package io.dev.mapaper.presentation.ui.component.tutorial

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.OnAmberBronze
import io.dev.mapaper.presentation.theme.SurfaceS2

/**
 * Three-step tutorial overlay — a faithful port of the prototype `.tutorial-dialog`.
 *
 * Layout (top → bottom): close button (top-right), step dots, step content (icon / title / body),
 * a full-width nav row with a 1/3-width Back and a 2/3-width Next, then a "Skip Tutorial" text
 * link (hidden on step 3, per IDS v1.1 §5.9). The dialog is capped at 360dp wide and centered,
 * so it stays a compact card on large screens instead of stretching edge-to-edge.
 *
 * Rendered above map chrome in MapScreen, triggered by TutorialUiState.isVisible.
 * FLAG_SECURE is NOT applied here — only on PreviewCropScreen.
 */
@Composable
fun TutorialOverlay(
    currentStep: Int,
    isVisible: Boolean,
    onClose: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onGotIt: () -> Unit,
    onSkip: () -> Unit,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            // Scrim covers the full screen; 24dp padding (prototype `.tutorial-overlay` padding)
            // keeps the centered dialog clear of the edges on the smallest phones.
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            val overlayCD = stringResource(R.string.tutorial_overlay_description, currentStep + 1)
            Card(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .semantics { contentDescription = overlayCD },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceS2.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.tutorial_close_cd),
                            tint = ContentSecondary,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Step dots — at the TOP of the dialog (prototype `.tutorial-dots`,
                        // margin-bottom 24px), active dot amber + enlarged.
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) { index ->
                                val active = index == currentStep
                                Box(
                                    modifier = Modifier
                                        .size(if (active) 10.dp else 8.dp)
                                        .background(
                                            color = if (active) AmberBronze else Color.White.copy(alpha = 0.18f),
                                            shape = CircleShape,
                                        ),
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        val (emoji, headline, body) = when (currentStep) {
                            0 -> Triple(
                                stringResource(R.string.tutorial_step1_emoji),
                                stringResource(R.string.tutorial_step1_headline),
                                stringResource(R.string.tutorial_step1_body),
                            )
                            1 -> Triple(
                                stringResource(R.string.tutorial_step2_emoji),
                                stringResource(R.string.tutorial_step2_headline),
                                stringResource(R.string.tutorial_step2_body),
                            )
                            else -> Triple(
                                stringResource(R.string.tutorial_step3_emoji),
                                stringResource(R.string.tutorial_step3_headline),
                                stringResource(R.string.tutorial_step3_body),
                            )
                        }

                        Text(
                            text = emoji,
                            fontSize = 48.sp,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ContentPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ContentSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 280.dp),
                        )

                        Spacer(Modifier.height(28.dp))

                        // Step 0: full-width Next so the button is centered — an empty Back
                        // placeholder would offset it to the right 2/3 of the card.
                        // Steps 1+: Back (weight 1f) + Next/Got It (weight 2f) side-by-side
                        // (prototype `.tutorial-btn-back { flex:1 }` / `.tutorial-btn-next { flex:2 }`).
                        val isLastStep = currentStep >= 2
                        if (currentStep == 0) {
                            Button(
                                onClick = onNext,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberBronze,
                                    contentColor = OnAmberBronze,
                                ),
                            ) {
                                Text(
                                    text = stringResource(R.string.tutorial_next),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Button(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.04f),
                                        contentColor = ContentPrimary,
                                    ),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                                ) {
                                    Text(
                                        text = stringResource(R.string.tutorial_back),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Button(
                                    onClick = { if (isLastStep) onGotIt() else onNext() },
                                    modifier = Modifier
                                        .weight(2f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AmberBronze,
                                        contentColor = OnAmberBronze,
                                    ),
                                ) {
                                    Text(
                                        text = stringResource(
                                            if (isLastStep) R.string.tutorial_got_it else R.string.tutorial_next,
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                    )
                                }
                            }
                        }

                        // "Skip Tutorial" — visible on steps 1–2, hidden on step 3 (IDS v1.1 §5.9).
                        // Uses an invisible placeholder on step 3 so layout height stays stable.
                        if (currentStep < 2) {
                            TextButton(onClick = onSkip) {
                                Text(
                                    text = stringResource(R.string.tutorial_skip),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ContentSecondary,
                                )
                            }
                        } else {
                            Spacer(Modifier.height(36.dp))
                        }
                    }
                }
            }
        }
    }
}
