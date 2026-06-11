package io.dev.mapaper.presentation.ui.component.fab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BorderStrong
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.GoogleSansFlex
import io.dev.mapaper.presentation.theme.OnAmberBronze
import io.dev.mapaper.presentation.theme.PillShape
import io.dev.mapaper.presentation.theme.SurfaceS3
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * IDS §3.5 Cartographic Luxe action dock — horizontal 5-button pill (DF-001).
 * Button order: Random · Search · Save (amber) · History · Settings.
 * AnimatedVisibility is applied by MapScreen — this component renders fully when called.
 * Buttons use the horizontal floating pill layout matching the approved prototype.
 */
@Composable
fun MapFabStack(
    onRandomLandmark: () -> Unit,
    onSearchLandmarks: () -> Unit,
    onSaveWallpaper: () -> Unit,
    onHistoryLandmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    // Horizontal pill dock (DF-001, prototype `.dock-inner`): opaque s3 surface, hairline
    // border-2, and a soft drop shadow (0 8px 32px). True CSS backdrop blur is unavailable in
    // Compose without an extra (locked) dependency; the opaque s3 fill matches the design color.
    Surface(
        modifier = modifier,
        shape = PillShape,
        color = SurfaceS3,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, BorderStrong),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockButton(
                iconResId = R.drawable.ic_shuffle,
                label = stringResource(R.string.map_fab_random_label),
                contentDescription = stringResource(R.string.map_fab_random_description),
                onClick = onRandomLandmark,
                large = large,
            )
            DockButton(
                iconResId = R.drawable.ic_search,
                label = stringResource(R.string.map_fab_search_label),
                contentDescription = stringResource(R.string.map_fab_search_description),
                onClick = onSearchLandmarks,
                large = large,
            )
            DockButton(
                iconResId = R.drawable.ic_save,
                label = stringResource(R.string.map_fab_save_label),
                contentDescription = stringResource(R.string.map_fab_save_description),
                onClick = onSaveWallpaper,
                isAccent = true,
                large = large,
            )
            DockButton(
                iconResId = R.drawable.ic_history,
                label = stringResource(R.string.map_fab_history_label),
                contentDescription = stringResource(R.string.map_fab_history_description),
                onClick = onHistoryLandmarks,
                large = large,
            )
            DockButton(
                iconResId = R.drawable.ic_settings,
                label = stringResource(R.string.map_fab_settings_label),
                contentDescription = stringResource(R.string.map_fab_settings_description),
                onClick = onOpenSettings,
                large = large,
            )
        }
    }
}

@Composable
private fun DockButton(
    iconResId: Int,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    isAccent: Boolean = false,
    large: Boolean = false,
) {
    // `large` mirrors the prototype's `@media (min-width: 600px)` dock bump (56/64 -> 64/72).
    val buttonSize = when {
        isAccent && large -> 72.dp
        isAccent -> 64.dp
        large -> 64.dp
        else -> 56.dp
    }
    val iconSize = when {
        isAccent -> if (large) 24.dp else 22.dp
        else -> if (large) 22.dp else 20.dp
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(if (isAccent) AmberBronze else Color.Transparent)
            .semantics { role = Role.Button }
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = contentDescription,
            tint = if (isAccent) OnAmberBronze else ContentPrimary,
            modifier = Modifier.size(iconSize),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            style = TextStyle(
                fontFamily = GoogleSansFlex,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp,
            ),
            color = if (isAccent) OnAmberBronze else ContentDisabled,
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
        )
    }
}
