package io.dev.mapaper.presentation.ui.component.fab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.OnAmberBronze

/**
 * Vertical stack of 4 circular FABs (bottom-to-top: settings, save, random, browse).
 * All FABs use Amber Bronze (#E8A74B) — the Cartographic Luxe primary accent (IDS v1.1 §4).
 * AnimatedVisibility (show/hide) is applied in MapScreen, not here, keeping this component pure.
 */
@Composable
fun MapFabStack(
    onBrowseLandmarks: () -> Unit,
    onRandomLandmark: () -> Unit,
    onSaveWallpaper: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        MapFab(
            iconResId = R.drawable.ic_public,
            contentDescription = stringResource(R.string.map_fab_landmarks_description),
            onClick = onBrowseLandmarks,
        )
        MapFab(
            iconResId = R.drawable.ic_shuffle,
            contentDescription = stringResource(R.string.map_fab_random_description),
            onClick = onRandomLandmark,
        )
        MapFab(
            iconResId = R.drawable.ic_save,
            contentDescription = stringResource(R.string.map_fab_save_description),
            onClick = onSaveWallpaper,
        )
        MapFab(
            iconResId = R.drawable.ic_settings,
            contentDescription = stringResource(R.string.map_fab_settings_description),
            onClick = onOpenSettings,
        )
    }
}

/** Single amber bronze circular FAB. */
@Composable
private fun MapFab(
    iconResId: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = AmberBronze,
        contentColor = OnAmberBronze,
        shape = CircleShape,
        modifier = Modifier.size(48.dp),
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = contentDescription,
        )
    }
}
