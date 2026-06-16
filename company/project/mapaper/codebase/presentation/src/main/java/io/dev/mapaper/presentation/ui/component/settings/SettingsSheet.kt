package io.dev.mapaper.presentation.ui.component.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS2
import io.dev.mapaper.presentation.ui.component.common.MapaperChip
import io.dev.mapaper.presentation.ui.component.common.MapaperToggle
import io.dev.mapaper.presentation.ui.component.common.ResponsiveSheet
import io.dev.mapaper.presentation.ui.viewmodel.SettingsViewModel
import androidx.compose.ui.tooling.preview.Preview
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Settings sheet — four sections: Map Display, Map Labels, Privacy, Help.
 * Light preset chips animate in when Auto is disabled.
 * All strings via stringResource. Compact bottom sheet on phones, left side-panel on the
 * foldable inner screen via [ResponsiveSheet].
 */
@Composable
fun SettingsSheet(
    settingsViewModel: SettingsViewModel,
    onDismiss: () -> Unit,
    onReplayTutorial: () -> Unit = {},
) {
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ResponsiveSheet(
        title = stringResource(R.string.settings_title),
        closeContentDescription = stringResource(R.string.settings_close),
        onDismiss = onDismiss,
        skipPartiallyExpanded = true,
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {

            // ── Map Display ────────────────────────────────────────────────────────────
            SectionHeading(R.string.settings_map_display_heading)

            SettingsToggleRow(
                labelResId = R.string.settings_auto_light_preset_label,
                bodyResId = R.string.settings_auto_light_preset_body,
                checked = settingsState.autoLightPreset,
                onCheckedChange = settingsViewModel::setAutoLightPreset,
            )

            // Manual preset chips — visible when auto is off
            AnimatedVisibility(visible = !settingsState.autoLightPreset) {
                val presets = listOf(
                    LightPreset.DAWN  to R.string.settings_light_preset_dawn,
                    LightPreset.DAY   to R.string.settings_light_preset_day,
                    LightPreset.DUSK  to R.string.settings_light_preset_dusk,
                    LightPreset.NIGHT to R.string.settings_light_preset_night,
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth().background(SurfaceS2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(presets, key = { it.first.name }) { (preset, labelRes) ->
                        MapaperChip(
                            label = stringResource(labelRes),
                            selected = settingsState.manualLightPreset == preset,
                            onClick = { settingsViewModel.setManualLightPreset(preset) },
                        )
                    }
                }
            }

            SettingsToggleRow(
                labelResId = R.string.settings_show_3d_landmarks_label,
                bodyResId = R.string.settings_show_3d_landmarks_body,
                checked = settingsState.show3dLandmarks,
                onCheckedChange = settingsViewModel::setShow3dLandmarks,
            )
            SettingsToggleRow(
                labelResId = R.string.settings_show_3d_buildings_label,
                bodyResId = R.string.settings_show_3d_buildings_body,
                checked = settingsState.show3dBuildings,
                onCheckedChange = settingsViewModel::setShow3dBuildings,
            )
            SettingsToggleRow(
                labelResId = R.string.settings_auto_hide_controls_label,
                bodyResId = R.string.settings_auto_hide_controls_body,
                checked = settingsState.autoHideControls,
                onCheckedChange = settingsViewModel::setAutoHideControls,
            )

            // ── Map Labels ────────────────────────────────────────────────────────────
            SectionHeading(R.string.settings_map_labels_heading)

            SettingsToggleRow(
                labelResId = R.string.settings_show_place_labels_label,
                bodyResId = R.string.settings_show_place_labels_body,
                checked = settingsState.showPlaceLabels,
                onCheckedChange = settingsViewModel::setShowPlaceLabels,
            )
            SettingsToggleRow(
                labelResId = R.string.settings_show_road_labels_label,
                bodyResId = R.string.settings_show_road_labels_body,
                checked = settingsState.showRoadLabels,
                onCheckedChange = settingsViewModel::setShowRoadLabels,
            )
            SettingsToggleRow(
                labelResId = R.string.settings_show_poi_labels_label,
                bodyResId = R.string.settings_show_poi_labels_body,
                checked = settingsState.showPoiLabels,
                onCheckedChange = settingsViewModel::setShowPoiLabels,
            )
            SettingsToggleRow(
                labelResId = R.string.settings_show_transit_labels_label,
                bodyResId = R.string.settings_show_transit_labels_body,
                checked = settingsState.showTransitLabels,
                onCheckedChange = settingsViewModel::setShowTransitLabels,
            )

            // ── Privacy ───────────────────────────────────────────────────────────────
            SectionHeading(R.string.settings_privacy_heading)

            SettingsToggleRow(
                labelResId = R.string.settings_telemetry_label,
                bodyResId = R.string.settings_telemetry_body,
                checked = settingsState.telemetryEnabled,
                onCheckedChange = settingsViewModel::setTelemetryEnabled,
                toggleTestTag = "settings_telemetry_toggle",
            )

            // Mapbox Privacy Policy link
            val privacyPolicyCD = stringResource(R.string.settings_privacy_policy_cd)
            val privacyPolicyUrl = stringResource(R.string.settings_privacy_policy_url)
            Text(
                text = stringResource(R.string.settings_privacy_policy_label),
                style = MaterialTheme.typography.bodyMedium,
                color = AmberBronze,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = privacyPolicyCD
                        role = Role.Button
                    }
                    .clickable {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(privacyPolicyUrl),
                                ),
                            )
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )

            // ── Help ──────────────────────────────────────────────────────────────────
            SectionHeading(R.string.settings_help_heading)

            val replayTutorialCD = stringResource(R.string.settings_replay_tutorial_cd)
            SettingsActionRow(
                labelResId = R.string.settings_replay_tutorial_label,
                bodyResId = R.string.settings_replay_tutorial_body,
                onClick = onReplayTutorial,
                contentDescription = replayTutorialCD,
            )

            // ── Attribution + Version ─────────────────────────────────────────────────
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.settings_attribution_label),
                style = MaterialTheme.typography.labelSmall,
                color = ContentSecondary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_version_label),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(R.string.settings_version_value),
                    style = MaterialTheme.typography.labelSmall,
                    color = ContentSecondary,
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(textResId: Int) {
    // Amber, bold, uppercase, letter-spaced
    Text(
        text = stringResource(textResId).uppercase(),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        color = AmberBronze,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsToggleRow(
    labelResId: Int,
    bodyResId: Int? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    toggleTestTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceS2)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = stringResource(labelResId),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (bodyResId != null) {
                Text(
                    text = stringResource(bodyResId),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ContentSecondary,
                )
            }
        }
        MapaperToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (toggleTestTag != null) Modifier.testTag(toggleTestTag) else Modifier,
        )
    }
}

@Composable
private fun SettingsActionRow(
    labelResId: Int,
    bodyResId: Int? = null,
    onClick: () -> Unit,
    contentDescription: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceS2)
            .semantics {
                role = Role.Button
                contentDescription?.let { this.contentDescription = it }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = stringResource(labelResId),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (bodyResId != null) {
                Text(
                    text = stringResource(bodyResId),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ContentSecondary,
                )
            }
        }
        Text(
            text = "›",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal,
            ),
            color = ContentSecondary,
            modifier = Modifier.padding(end = 4.dp),
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(name = "SettingsToggleRow — on", showBackground = true, backgroundColor = 0xFF131316, widthDp = 390)
@Composable
private fun PreviewSettingsToggleRowOn() {
    MapaperTheme {
        SettingsToggleRow(
            labelResId = R.string.settings_auto_light_preset_label,
            bodyResId = R.string.settings_auto_light_preset_body,
            checked = true,
            onCheckedChange = {},
        )
    }
}

@Preview(name = "SettingsToggleRow — off", showBackground = true, backgroundColor = 0xFF131316, widthDp = 390)
@Composable
private fun PreviewSettingsToggleRowOff() {
    MapaperTheme {
        SettingsToggleRow(
            labelResId = R.string.settings_telemetry_label,
            bodyResId = R.string.settings_telemetry_body,
            checked = false,
            onCheckedChange = {},
        )
    }
}
