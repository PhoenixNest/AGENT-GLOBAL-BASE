package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.GlassOverlay
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Ambient status pill (IDS §3.1, DF-003): city · HH:MM · light-preset emoji.
 * Always present at 60% opacity; fades to 100% when chrome is visible.
 * Positioned top-left by caller (MapScreen).
 */
@Composable
fun NowPill(
    city: String,
    lightPresetEmoji: String,
    isChromeVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    var timeText by remember { mutableStateOf(currentTimeText()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            timeText = currentTimeText()
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (isChromeVisible) 0f else 0.6f,
        label = "now_pill_alpha",
    )

    val pillDescription = stringResource(R.string.map_now_pill_description, city, lightPresetEmoji)
    Row(
        modifier = modifier
            .alpha(alpha)
            .semantics { contentDescription = pillDescription }
            .clip(RoundedCornerShape(16.dp))
            .background(GlassOverlay)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_location_on),
            contentDescription = null,
            tint = ContentPrimary,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = " $city · $timeText · $lightPresetEmoji",
            style = MaterialTheme.typography.labelSmall,
            color = ContentPrimary,
        )
    }
}

private fun currentTimeText(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(name = "NowPill — chrome visible", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewNowPillVisible() {
    MapaperTheme {
        NowPill(city = "Munich", lightPresetEmoji = "☀️", isChromeVisible = true)
    }
}

@Preview(name = "NowPill — chrome hidden (dimmed)", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewNowPillDimmed() {
    MapaperTheme {
        NowPill(city = "Tokyo", lightPresetEmoji = "🌙", isChromeVisible = false)
    }
}
