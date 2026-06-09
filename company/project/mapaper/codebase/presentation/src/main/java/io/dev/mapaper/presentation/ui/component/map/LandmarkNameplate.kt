package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.theme.ContentSecondary

/**
 * Top-left canvas overlay: landmark name (Bonheur Royale displayLarge),
 * city/country subtitle (bodyMedium), and decimal-degree coordinates (labelSmall/Roboto Mono).
 * Always visible when a landmark is selected — not chrome-gated (IDS v1.1 §3.1).
 */
@Composable
fun LandmarkNameplate(
    landmark: Landmark,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(start = 20.dp, top = 56.dp)) {
        Text(
            text = landmark.name,
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "${landmark.city}, ${landmark.country}",
            style = MaterialTheme.typography.bodyMedium,
            color = ContentSecondary,
        )
        Text(
            text = "%.4f, %.4f".format(landmark.lat, landmark.lng),
            style = MaterialTheme.typography.labelSmall,
            color = ContentSecondary,
        )
    }
}
