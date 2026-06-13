package io.dev.mapaper.presentation.ui.component.fab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.Dp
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
 * Cartographic Luxe action dock — horizontal 5-button pill.
 * Button order: Random · Search · Save (amber) · History · Settings.
 * AnimatedVisibility is applied by MapScreen — this component renders fully when called.
 *
 * [fillWidth] spreads the four secondary buttons across the dock (the centered amber Save button
 * keeps its fixed circle) so the dock fits the right control rail without clipping — mirroring the
 * prototype's flex dock, where the buttons shrink to the panel width. Labels always stay on one line.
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
    fillWidth: Boolean = false,
) {
    // Horizontal pill dock: opaque s3 surface, hairline border, and a soft drop shadow (0 8px 32px).
    Surface(
        modifier = modifier,
        shape = PillShape,
        color = SurfaceS3,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, BorderStrong),
    ) {
        Row(
            modifier = (if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(if (fillWidth) 2.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Secondary buttons flex to share the dock width in rail mode (weight); the amber Save
            // button always keeps a fixed circle, so the weighted cells absorb the size difference.
            val cellModifier = if (fillWidth) Modifier.weight(1f) else Modifier
            DockButton(
                iconResId = R.drawable.ic_shuffle,
                label = stringResource(R.string.map_fab_random_label),
                contentDescription = stringResource(R.string.map_fab_random_description),
                onClick = onRandomLandmark,
                large = large,
                fillWidth = fillWidth,
                modifier = cellModifier,
            )
            DockButton(
                iconResId = R.drawable.ic_search,
                label = stringResource(R.string.map_fab_search_label),
                contentDescription = stringResource(R.string.map_fab_search_description),
                onClick = onSearchLandmarks,
                large = large,
                fillWidth = fillWidth,
                modifier = cellModifier,
            )
            DockButton(
                iconResId = R.drawable.ic_save,
                label = stringResource(R.string.map_fab_save_label),
                contentDescription = stringResource(R.string.map_fab_save_description),
                onClick = onSaveWallpaper,
                isAccent = true,
                large = large,
                fillWidth = fillWidth,
            )
            DockButton(
                iconResId = R.drawable.ic_history,
                label = stringResource(R.string.map_fab_history_label),
                contentDescription = stringResource(R.string.map_fab_history_description),
                onClick = onHistoryLandmarks,
                large = large,
                fillWidth = fillWidth,
                modifier = cellModifier,
            )
            DockButton(
                iconResId = R.drawable.ic_settings,
                label = stringResource(R.string.map_fab_settings_label),
                contentDescription = stringResource(R.string.map_fab_settings_description),
                onClick = onOpenSettings,
                large = large,
                fillWidth = fillWidth,
                modifier = cellModifier,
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
    fillWidth: Boolean = false,
    modifier: Modifier = Modifier,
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

    if (fillWidth && !isAccent) {
        // Rail mode secondary button: a weighted cell (transparent) that fills its share of the dock.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = modifier
                .height(buttonSize)
                .clip(PillShape)
                .semantics { role = Role.Button }
                .clickable(onClick = onClick),
        ) {
            DockButtonContent(iconResId, label, contentDescription, iconSize, isAccent)
        }
    } else {
        // Fixed-size circular button: the amber Save button, and every button in the phone dock.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = modifier
                .size(buttonSize)
                .clip(CircleShape)
                .background(if (isAccent) AmberBronze else Color.Transparent)
                .semantics { role = Role.Button }
                .clickable(onClick = onClick),
        ) {
            DockButtonContent(iconResId, label, contentDescription, iconSize, isAccent)
        }
    }
}

@Composable
private fun DockButtonContent(
    iconResId: Int,
    label: String,
    contentDescription: String,
    iconSize: Dp,
    isAccent: Boolean,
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
        maxLines = 1,
        softWrap = false,
    )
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
