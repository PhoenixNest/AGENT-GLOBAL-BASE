package io.dev.mapaper.presentation.ui.component.filter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.ChipSelectedBackground
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.GlassOverlay
import io.dev.mapaper.presentation.theme.filterSwatchColor
import io.dev.mapaper.presentation.ui.viewmodel.FilterViewModel
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Horizontal filter reel — 14 chips in CDO-locked canonical order (Filter Style Guide v1.1).
 * Active chip: semi-transparent amber BG + amber label (DF-023).
 * Each chip has an 8dp color swatch dot before the label (DF-011).
 * Chip corner radius: 8dp (DF-012). Container height: 48dp (DF-013).
 */
@Composable
fun FilterStrip(
    filterViewModel: FilterViewModel,
    modifier: Modifier = Modifier,
) {
    val filterUiState by filterViewModel.uiState.collectAsStateWithLifecycle()

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = GlassOverlay,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            )
            .height(48.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(items = filterUiState.availableFilters, key = { it.name }) { filter ->
            FilterChip(
                filter = filter,
                isSelected = filter == filterUiState.selectedFilter,
                onSelect = { filterViewModel.selectFilter(filter) },
            )
        }
    }
}

@Composable
private fun FilterChip(
    filter: FilterType,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val backgroundColor = if (isSelected) ChipSelectedBackground else Color.Transparent
    val labelColor = if (isSelected) AmberBronze else ContentSecondary

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor,
        modifier = Modifier.clickable(onClick = onSelect),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(filterSwatchColor(filter)),
            )
            Text(
                text = stringResource(id = filterLabelRes(filter)),
                style = MaterialTheme.typography.labelMedium,
                color = labelColor,
            )
        }
    }
}

private fun filterLabelRes(filter: FilterType): Int = when (filter) {
    FilterType.ORIGINAL      -> R.string.filter_original_label
    FilterType.WARM          -> R.string.filter_warm_label
    FilterType.CINEMATIC     -> R.string.filter_cinematic_label
    FilterType.CROSS_PROCESS -> R.string.filter_cross_process_label
    FilterType.FADED         -> R.string.filter_faded_label
    FilterType.VIVID         -> R.string.filter_vivid_label
    FilterType.DRAMA         -> R.string.filter_drama_label
    FilterType.SEPIA         -> R.string.filter_sepia_label
    FilterType.BLEACH_BYPASS -> R.string.filter_bleach_bypass_label
    FilterType.TILT_SHIFT    -> R.string.filter_tilt_shift_label
    FilterType.VIGNETTE      -> R.string.filter_vignette_label
    FilterType.MONO          -> R.string.filter_mono_label
    FilterType.NOIR          -> R.string.filter_noir_label
    FilterType.COOL          -> R.string.filter_cool_label
}

// ─── Previews ─────────────────────────────────────────────────────────────────

/**
 * Static preview: renders the chip reel with WARM pre-selected.
 * FilterStrip normally depends on FilterViewModel, so we render the chip row directly.
 */
@Preview(name = "FilterChip — unselected", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewFilterChipUnselected() {
    MapaperTheme {
        FilterChip(
            filter = FilterType.WARM,
            isSelected = false,
            onSelect = {},
        )
    }
}

@Preview(name = "FilterChip — selected", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewFilterChipSelected() {
    MapaperTheme {
        FilterChip(
            filter = FilterType.CINEMATIC,
            isSelected = true,
            onSelect = {},
        )
    }
}
