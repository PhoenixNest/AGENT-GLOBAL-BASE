package io.dev.mapaper.presentation.ui.component.filter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.CardShape
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.theme.filterSwatchBrush
import io.dev.mapaper.presentation.theme.filterSwatchColor
import io.dev.mapaper.presentation.ui.component.common.ChipAccent
import io.dev.mapaper.presentation.ui.component.common.MapaperChip
import io.dev.mapaper.presentation.ui.viewmodel.FilterViewModel
import androidx.compose.foundation.lazy.grid.items as gridItems

/**
 * Horizontal filter reel — 14 chips in the canonical order.
 * Chips are bespoke [MapaperChip]s (full-pill, always-on border, 10dp color dot). Active chips
 * read amber, except cool-temperature filters (Mono / Noir / Cool) which read blue.
 * The reel track itself is transparent — chips float over the map.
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
            .height(56.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(items = filterUiState.availableFilters, key = { it.name }) { filter ->
            val filterLabel = stringResource(id = filterLabelRes(filter))
            val isActive = filter == filterUiState.selectedFilter
            MapaperChip(
                label = filterLabel,
                selected = isActive,
                onClick = { filterViewModel.selectFilter(filter) },
                dotColor = filterSwatchColor(filter),
                dotBrush = filterSwatchBrush(filter),
                accent = if (filter in CoolFilters) ChipAccent.Cool else ChipAccent.Amber,
                modifier = Modifier.testTag("filter_chip_${filter.name}"),
                contentDescription = if (isActive) {
                    stringResource(R.string.filter_chip_active_description, filterLabel)
                } else {
                    stringResource(R.string.filter_chip_description, filterLabel)
                },
            )
        }
    }
}

/**
 * Expanded-layout filter palette — the same 14 chips laid out as a 2-column grid inside the right
 * control rail (a 2-column grid @840dp).
 * Chips become full-width, left-aligned, 16dp-radius ([CardShape]) cards; the grid scrolls within a
 * 260dp cap.
 */
@Composable
fun FilterGrid(
    filterViewModel: FilterViewModel,
    modifier: Modifier = Modifier,
) {
    val filterUiState by filterViewModel.uiState.collectAsStateWithLifecycle()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 260.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        gridItems(items = filterUiState.availableFilters, key = { it.name }) { filter ->
            val filterLabel = stringResource(id = filterLabelRes(filter))
            val isActive = filter == filterUiState.selectedFilter
            MapaperChip(
                label = filterLabel,
                selected = isActive,
                onClick = { filterViewModel.selectFilter(filter) },
                dotColor = filterSwatchColor(filter),
                dotBrush = filterSwatchBrush(filter),
                accent = if (filter in CoolFilters) ChipAccent.Cool else ChipAccent.Amber,
                shape = CardShape,
                horizontalPadding = 10.dp,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().testTag("filter_chip_${filter.name}"),
                contentDescription = if (isActive) {
                    stringResource(R.string.filter_chip_active_description, filterLabel)
                } else {
                    stringResource(R.string.filter_chip_description, filterLabel)
                },
            )
        }
    }
}

/** Cool-temperature filters render the blue active accent. */
private val CoolFilters = setOf(FilterType.MONO, FilterType.NOIR, FilterType.COOL)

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

@Preview(name = "FilterChip — unselected", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewFilterChipUnselected() {
    MapaperTheme {
        MapaperChip(
            label = stringResource(filterLabelRes(FilterType.WARM)),
            selected = false,
            onClick = {},
            dotColor = filterSwatchColor(FilterType.WARM),
        )
    }
}

@Preview(name = "FilterChip — selected", showBackground = true, backgroundColor = 0xFF0D0D11)
@Composable
private fun PreviewFilterChipSelected() {
    MapaperTheme {
        MapaperChip(
            label = stringResource(filterLabelRes(FilterType.CINEMATIC)),
            selected = true,
            onClick = {},
            dotColor = filterSwatchColor(FilterType.CINEMATIC),
        )
    }
}
