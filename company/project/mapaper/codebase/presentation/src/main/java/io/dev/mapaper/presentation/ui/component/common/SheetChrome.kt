package io.dev.mapaper.presentation.ui.component.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.BorderStrong
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.PillShape
import io.dev.mapaper.presentation.theme.SurfaceS3

/**
 * Shared bottom-sheet chrome matching the prototype (IDS §5.x):
 * - [MapaperSheetHandle]: 36x4 grabber pill (prototype `.sheet-handle`) for the compact
 *   `ModalBottomSheet` `dragHandle` slot.
 * - [MapaperSheetHeader]: cursive Bonheur title + circular close button (`.sheet-title` / `.sheet-close`).
 * - [SheetCloseButton]: 36dp circular `s3` button with hairline border.
 *
 * Reused by both the compact bottom-sheet and the expanded left side-panel forms (Phase 2).
 */
@Composable
fun MapaperSheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 4.dp)
                .clip(PillShape)
                .background(BorderStrong),
        )
    }
}

@Composable
fun MapaperSheetHeader(
    title: String,
    closeContentDescription: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.displayMedium,
            color = ContentPrimary,
            modifier = Modifier.weight(1f),
        )
        SheetCloseButton(contentDescription = closeContentDescription, onClose = onClose)
    }
}

@Composable
fun SheetCloseButton(
    contentDescription: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(SurfaceS3)
            .border(width = 1.dp, color = BorderSubtle, shape = CircleShape)
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = contentDescription,
            tint = ContentSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}
