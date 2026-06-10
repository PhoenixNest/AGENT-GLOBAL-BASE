package io.dev.mapaper.presentation.ui.component.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BorderStrong
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.theme.OnAmberBronze
import io.dev.mapaper.presentation.theme.PillShape
import io.dev.mapaper.presentation.theme.SurfaceS4

/**
 * Bespoke MD3 toggle replicating the prototype `.md3-toggle` exactly (IDS §5.8):
 * 52x32 track (s4 -> primary), 2dp border (border-2 -> primary), 24dp knob (c3 -> on-primary)
 * with 20dp animated travel. Replaces the stock Material [androidx.compose.material3.Switch],
 * whose proportions and colors cannot match the approved design.
 */
@Composable
fun MapaperToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) AmberBronze else SurfaceS4,
        label = "toggleTrack",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) AmberBronze else BorderStrong,
        label = "toggleBorder",
    )
    val knobColor by animateColorAsState(
        targetValue = if (checked) OnAmberBronze else ContentDisabled,
        label = "toggleKnob",
    )
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        label = "toggleOffset",
    )

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(PillShape)
            .background(trackColor)
            .border(width = 2.dp, color = borderColor, shape = PillShape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .padding(start = 4.dp)
                .offset(x = knobOffset)
                .size(24.dp)
                .clip(CircleShape)
                .background(knobColor),
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(name = "MapaperToggle", showBackground = true, backgroundColor = 0xFF1B1B1F)
@Composable
private fun PreviewMapaperToggle() {
    MapaperTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            MapaperToggle(checked = true, onCheckedChange = {})
        }
    }
}

@Preview(name = "MapaperToggle — off", showBackground = true, backgroundColor = 0xFF1B1B1F)
@Composable
private fun PreviewMapaperToggleOff() {
    MapaperTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            MapaperToggle(checked = false, onCheckedChange = {})
        }
    }
}
