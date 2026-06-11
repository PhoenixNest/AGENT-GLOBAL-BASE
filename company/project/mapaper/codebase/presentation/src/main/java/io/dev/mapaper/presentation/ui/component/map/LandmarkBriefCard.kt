package io.dev.mapaper.presentation.ui.component.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BgDeep
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.ui.util.landmarkGradient
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Idle editorial "Landmark Brief" card (MTR-01, prototype `.landmark-brief`).
 * Shown when chrome is hidden: a glass card with a gradient accent bar, a "LANDMARK BRIEF" tag,
 * a 3-line brief paragraph, and a "Details ›" affordance that opens the detail sheet.
 * Visibility is gated by the caller (MapScreen) — visible only when controls are hidden.
 */
@Composable
fun LandmarkBriefCard(
    brief: String,
    seed: String,
    onDetailsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BgDeep.copy(alpha = 0.76f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(landmarkGradient(seed)),
        )
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)) {
            Text(
                text = stringResource(R.string.map_brief_tag).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = ContentDisabled,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = brief,
                style = MaterialTheme.typography.bodyMedium,
                color = ContentPrimary.copy(alpha = 0.78f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            val detailsBriefCD = stringResource(R.string.map_brief_details_button_cd)
            Text(
                text = stringResource(R.string.map_brief_details_action),
                style = MaterialTheme.typography.labelSmall,
                color = AmberBronze,
                modifier = Modifier
                    .semantics {
                        contentDescription = detailsBriefCD
                        role = Role.Button
                    }
                    .clickable(onClick = onDetailsClick),
            )
        }
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(name = "LandmarkBriefCard", showBackground = true, backgroundColor = 0xFF0D0D11, widthDp = 360)
@Composable
private fun PreviewLandmarkBriefCard() {
    MapaperTheme {
        LandmarkBriefCard(
            brief = "Dedicated in 1886, this copper statue was a gift from France and stands as an " +
                "enduring symbol of freedom and democracy.",
            seed = "CL-001",
            onDetailsClick = {},
        )
    }
}
