package io.dev.mapaper.presentation.ui.component.panel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * History sheet — displays up to 200 recent landmark views/saves (NFR-DATA-01).
 * The 200-entry FIFO cap is enforced at HistoryRepositoryImpl; .take(200) here is a safety guard.
 * Clear button calls ClearHistoryUseCase via LandmarkPanelViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
    panelViewModel: LandmarkPanelViewModel,
    onDismiss: () -> Unit,
) {
    val historyState by panelViewModel.historyState.collectAsStateWithLifecycle()

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceS1) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.panel_landmark_history_heading),
                style = MaterialTheme.typography.headlineMedium,
            )
            if (historyState.entries.isNotEmpty()) {
                TextButton(onClick = panelViewModel::clearHistory) {
                    Text(stringResource(R.string.panel_landmark_history_clear_action))
                }
            }
        }

        if (historyState.entries.isEmpty()) {
            Text(
                text = stringResource(R.string.panel_landmark_history_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = ContentDisabled,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyColumn {
                items(historyState.entries.take(200), key = { it.timestamp }) { entry ->
                    HistoryEntryRow(entry = entry)
                }
            }
        }
    }
}

/**
 * Single history entry row — landmark ID in bodyMedium, filter index + formatted timestamp
 * in labelSmall/Roboto Mono. Timestamp formatted as "dd MMM yyyy HH:mm".
 */
@Composable
private fun HistoryEntryRow(entry: HistoryEntry) {
    val formattedDate = remember(entry.timestamp) {
        SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date(entry.timestamp))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = entry.landmarkId,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "Filter ${entry.filterIndex}  $formattedDate",
            style = MaterialTheme.typography.labelSmall,
            color = ContentSecondary,
        )
    }
}
