package io.dev.mapaper.presentation.ui.component.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.Blue
import io.dev.mapaper.presentation.theme.BlueDim
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.theme.PillShape
import io.dev.mapaper.presentation.theme.PrimaryDim
import io.dev.mapaper.presentation.theme.SurfaceS3

/** Active-state accent for [MapaperChip] (prototype `.active` vs `.active-cool`). */
enum class ChipAccent { Amber, Cool }

/**
 * Bespoke pill chip replicating the prototype `.filter-chip` (IDS §3.4): full-pill radius,
 * always-on `s3` fill + 1.5dp hairline border, optional 10dp leading color dot, and an active
 * state that switches to amber (`--mp-primary-dim`) or cool-blue (`--mp-blue-dim`). Presses
 * scale to 0.95. Replaces stock Material `FilterChip` across filter reel, country, and preset chips.
 */
@Composable
fun MapaperChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
    accent: ChipAccent = ChipAccent.Amber,
    shape: Shape = PillShape,
    contentDescription: String? = null,
) {
    val activeBg = if (accent == ChipAccent.Cool) BlueDim else PrimaryDim
    val activeBorder = if (accent == ChipAccent.Cool) Blue else AmberBronze
    val activeText = if (accent == ChipAccent.Cool) Blue else AmberBronze

    val backgroundColor = if (selected) activeBg else SurfaceS3
    val borderColor = if (selected) activeBorder else BorderSubtle
    val textColor = if (selected) activeText else ContentSecondary

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "chipScale")

    Row(
        modifier = modifier
            .semantics {
                role = Role.Button
                contentDescription?.let { this.contentDescription = it }
            }
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(backgroundColor)
            .border(width = 1.5.dp, color = borderColor, shape = shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(name = "MapaperChip", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewMapaperChip() {
    MapaperTheme {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MapaperChip("Original", selected = false, onClick = {}, dotColor = Color.White)
            MapaperChip("Warm", selected = true, onClick = {}, dotColor = AmberBronze)
            MapaperChip("Noir", selected = true, onClick = {}, dotColor = Color.DarkGray, accent = ChipAccent.Cool)
        }
    }
}
