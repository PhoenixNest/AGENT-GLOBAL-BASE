package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.GlassDeep
import io.dev.mapaper.presentation.theme.PillShape
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Panel peek pill (IDS §3.5, §5.2, MTR-04): content-width, centred glass pill button reading
 * "🗺 Browse landmarks ▲" (prototype `.peek-pill`: deep glass fill + hairline border + blur).
 * True backdrop blur is unavailable in Compose without a locked dependency; the 88%-opaque
 * [GlassDeep] fill matches the design color. Taps open the landmark browser panel.
 */
@Composable
fun PeekPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .clip(PillShape)
            .background(GlassDeep)
            .border(width = 1.dp, color = BorderSubtle, shape = PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.map_fab_peek_label),
            style = MaterialTheme.typography.labelMedium,
            color = ContentPrimary,
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(name = "PeekPill", showBackground = true, backgroundColor = 0xFF0D0D11, widthDp = 360)
@Composable
private fun PreviewPeekPill() {
    MapaperTheme {
        PeekPill(onClick = {})
    }
}
