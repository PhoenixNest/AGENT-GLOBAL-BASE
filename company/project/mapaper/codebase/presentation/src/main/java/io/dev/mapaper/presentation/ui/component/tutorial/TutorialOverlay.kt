package io.dev.mapaper.presentation.ui.component.tutorial

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BgDeep

/**
 * Three-step tutorial overlay (IDS §5.9, PA-02).
 * Rendered above map chrome in MapScreen, triggered by TutorialUiState.isVisible.
 * FLAG_SECURE is NOT applied here — only on PreviewCropScreen (ADR-007).
 */
@Composable
fun TutorialOverlay(
    currentStep: Int,
    isVisible: Boolean,
    onClose: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onGotIt: () -> Unit,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center,
        ) {
            val overlayCD = stringResource(R.string.tutorial_overlay_description, currentStep + 1)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .semantics { contentDescription = overlayCD },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BgDeep),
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
                            tint = Color.White,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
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
                            style = MaterialTheme.typography.displaySmall,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                        )

                        // Step indicator dots
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(if (index == currentStep) 10.dp else 6.dp)
                                        .background(
                                            color = if (index == currentStep) AmberBronze else Color.White.copy(alpha = 0.3f),
                                            shape = CircleShape,
                                        ),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (currentStep > 0) {
                                TextButton(onClick = onBack) {
                                    Text(
                                        text = stringResource(R.string.tutorial_back),
                                        color = Color.White.copy(alpha = 0.7f),
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(64.dp))
                            }

                            if (currentStep < 2) {
                                Button(
                                    onClick = onNext,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AmberBronze,
                                        contentColor = Color.Black,
                                    ),
                                ) {
                                    Text(stringResource(R.string.tutorial_next))
                                }
                            } else {
                                Button(
                                    onClick = onGotIt,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AmberBronze,
                                        contentColor = Color.Black,
                                    ),
                                ) {
                                    Text(stringResource(R.string.tutorial_got_it))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
