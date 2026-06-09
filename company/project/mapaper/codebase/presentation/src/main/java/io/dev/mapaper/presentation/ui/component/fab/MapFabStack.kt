package io.dev.mapaper.presentation.ui.component.fab

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.GlassOverlay
import io.dev.mapaper.presentation.theme.OnAmberBronze
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * IDS §3.5 Cartographic Luxe action dock — horizontal 5-button pill (DF-001) with a
 * peek handle above that opens the landmark panel (DF-002).
 * Button order: Random · Search · Save (amber) · History · Settings.
 * AnimatedVisibility is applied by MapScreen — this component renders fully when called.
 */
@Composable
fun MapFabStack(
    onRandomLandmark: () -> Unit,
    onSearchLandmarks: () -> Unit,
    onSaveWallpaper: () -> Unit,
    onHistoryLandmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onPeekPill: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Peek handle (DF-002): larger touch target with small visual indicator
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(64.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onPeekPill),
        ) {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(GlassOverlay),
            )
        }

        // Horizontal pill dock (DF-001): glass-morphism surface with 5 icon buttons
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = GlassOverlay,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DockButton(
                    iconResId = R.drawable.ic_shuffle,
                    contentDescription = stringResource(R.string.map_fab_random_description),
                    onClick = onRandomLandmark,
                )
                DockButton(
                    iconResId = R.drawable.ic_search,
                    contentDescription = stringResource(R.string.map_fab_search_description),
                    onClick = onSearchLandmarks,
                )
                DockButton(
                    iconResId = R.drawable.ic_save,
                    contentDescription = stringResource(R.string.map_fab_save_description),
                    onClick = onSaveWallpaper,
                    isAccent = true,
                )
                DockButton(
                    iconResId = R.drawable.ic_history,
                    contentDescription = stringResource(R.string.map_fab_history_description),
                    onClick = onHistoryLandmarks,
                )
                DockButton(
                    iconResId = R.drawable.ic_settings,
                    contentDescription = stringResource(R.string.map_fab_settings_description),
                    onClick = onOpenSettings,
                )
            }
        }
    }
}

@Composable
private fun DockButton(
    iconResId: Int,
    contentDescription: String,
    onClick: () -> Unit,
    isAccent: Boolean = false,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (isAccent) AmberBronze else Color.Transparent)
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = contentDescription,
            tint = if (isAccent) OnAmberBronze else ContentPrimary,
            modifier = Modifier.size(22.dp),
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(name = "MapFabStack", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewMapFabStack() {
    MapaperTheme {
        MapFabStack(
            onRandomLandmark = {},
            onSearchLandmarks = {},
            onSaveWallpaper = {},
            onHistoryLandmarks = {},
            onOpenSettings = {},
            onPeekPill = {},
        )
    }
}
