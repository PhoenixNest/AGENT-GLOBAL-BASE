package io.dev.mapaper.presentation.ui.state

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LightPreset

/** HistorySheet state — raw entries + enriched display rows. */
data class HistoryUiState(
    val entries: List<HistoryEntry> = emptyList(),
    val enrichedEntries: List<HistoryEntryEnriched> = emptyList(),
    val isLoading: Boolean = true,
)

/** Presentation-layer wrapper combining a HistoryEntry with its resolved Landmark. */
data class HistoryEntryEnriched(
    val entry: HistoryEntry,
    val landmark: Landmark?,
    val landmarkName: String,
    val landmarkCity: String,
    val landmarkCountry: String,
    val filterLabel: String,
    val lightPresetEmoji: String,
    val relativeTime: String,
)

fun HistoryEntry.lightPresetEmoji(): String = when (lightPreset) {
    LightPreset.DAWN  -> "🌅" // 🌅
    LightPreset.DAY   -> "☀️" // ☀️
    LightPreset.DUSK  -> "🌆" // 🌆
    LightPreset.NIGHT -> "🌙" // 🌙
}

fun HistoryEntry.lightPresetLabel(): String = when (lightPreset) {
    LightPreset.DAWN  -> "Dawn"
    LightPreset.DAY   -> "Day"
    LightPreset.DUSK  -> "Dusk"
    LightPreset.NIGHT -> "Night"
}

fun FilterType.displayLabel(): String = when (this) {
    FilterType.ORIGINAL      -> "Original"
    FilterType.WARM          -> "Warm"
    FilterType.CINEMATIC     -> "Cinematic"
    FilterType.CROSS_PROCESS -> "Cross-Process"
    FilterType.FADED         -> "Faded"
    FilterType.VIVID         -> "Vivid"
    FilterType.DRAMA         -> "Drama"
    FilterType.SEPIA         -> "Sepia"
    FilterType.BLEACH_BYPASS -> "Bleach Bypass"
    FilterType.TILT_SHIFT    -> "Tilt-Shift"
    FilterType.VIGNETTE      -> "Vignette"
    FilterType.MONO          -> "Mono"
    FilterType.NOIR          -> "Noir"
    FilterType.COOL          -> "Cool"
}

fun relativeTimeFrom(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000L       -> "Just now"
        diff < 3_600_000L    -> "${diff / 60_000L} min ago"
        diff < 86_400_000L   -> {
            val h = diff / 3_600_000L
            "$h hour${if (h > 1) "s" else ""} ago"
        }
        else -> {
            val d = diff / 86_400_000L
            "$d day${if (d > 1) "s" else ""} ago"
        }
    }
}
