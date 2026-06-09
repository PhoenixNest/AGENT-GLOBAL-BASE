package io.dev.mapaper.presentation.ui.component.panel

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import kotlinx.coroutines.delay

/**
 * Search sheet with a debounced text input — dispatches query 300 ms after the last keystroke.
 * Results are provided by SearchLandmarksUseCase via LandmarkPanelViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSheet(
    panelViewModel: LandmarkPanelViewModel,
    onLandmarkSelected: (Landmark) -> Unit,
    onDismiss: () -> Unit,
) {
    val searchState by panelViewModel.searchState.collectAsStateWithLifecycle()
    var queryText by remember { mutableStateOf("") }

    // Debounce: dispatch search 300 ms after typing pauses (R-SRCH-01)
    LaunchedEffect(queryText) {
        delay(300L)
        panelViewModel.onSearchQueryChanged(queryText)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = SurfaceS1) {
        OutlinedTextField(
            value = queryText,
            onValueChange = { queryText = it },
            placeholder = { Text(stringResource(R.string.panel_landmark_search_hint)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            singleLine = true,
        )

        LazyColumn {
            items(searchState.results, key = { it.id }) { landmark ->
                LandmarkRow(
                    landmark = landmark,
                    onClick = { onLandmarkSelected(landmark) },
                )
            }
        }
    }
}
