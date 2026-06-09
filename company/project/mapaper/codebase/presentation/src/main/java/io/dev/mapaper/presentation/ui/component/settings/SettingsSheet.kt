package io.dev.mapaper.presentation.ui.component.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.theme.SurfaceS2
import io.dev.mapaper.presentation.ui.viewmodel.SettingsViewModel

/**
 * Settings ModalBottomSheet — telemetry consent toggle, Mapbox attribution, app version.
 * Telemetry toggle persists via SetTelemetryConsentUseCase → SettingsRepositoryImpl → DataStore.
 * Attribution row satisfies Mapbox Terms of Service §2.4 (mandatory display).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settingsViewModel: SettingsViewModel,
    onDismiss: () -> Unit,
) {
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceS1) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        // Telemetry toggle row (NFR-TEL-01, SR-015)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceS2)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_telemetry_label),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(R.string.settings_telemetry_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ContentSecondary,
                )
            }
            Switch(
                checked = settingsState.telemetryEnabled,
                onCheckedChange = settingsViewModel::setTelemetryEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AmberBronze,
                    checkedTrackColor = SurfaceS2,
                ),
            )
        }

        // Mapbox attribution — mandatory under Mapbox ToS §2.4
        Text(
            text = stringResource(R.string.settings_attribution_label),
            style = MaterialTheme.typography.labelSmall,
            color = ContentSecondary,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
        )

        // App version row (version literal is a Phase 3 placeholder; Phase 4 wires BuildConfig.VERSION_NAME)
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
                text = "1.0.0",
                style = MaterialTheme.typography.labelSmall,
                color = ContentSecondary,
            )
        }
    }
}
