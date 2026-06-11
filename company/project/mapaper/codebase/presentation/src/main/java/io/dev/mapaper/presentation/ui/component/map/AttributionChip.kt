package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.GlassOverlay
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Mapbox + OSM attribution chip (IDS §3.6, Mapbox ToS §2.4 — mandatory display).
 * 40% opacity when chrome is hidden; 100% when visible (DF-004).
 * Positioned bottom-left by caller (MapScreen).
 */
@Composable
fun AttributionChip(
    isChromeVisible: Boolean,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val alpha by animateFloatAsState(
        targetValue = if (isChromeVisible) 1f else 0.4f,
        label = "attribution_alpha",
    )

    val attributionCD = stringResource(R.string.map_attribution_chip_description)
    Text(
        text = stringResource(R.string.map_attribution_chip),
        style = MaterialTheme.typography.labelSmall,
        color = ContentSecondary,
        modifier = modifier
            .alpha(alpha)
            .semantics { contentDescription = attributionCD }
            .clip(RoundedCornerShape(8.dp))
            .background(GlassOverlay)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(name = "AttributionChip — visible", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewAttributionChipVisible() {
    MapaperTheme { AttributionChip(isChromeVisible = true) }
}

@Preview(name = "AttributionChip — dimmed", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewAttributionChipDimmed() {
    MapaperTheme { AttributionChip(isChromeVisible = false) }
}
