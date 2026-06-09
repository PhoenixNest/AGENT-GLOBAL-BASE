package io.dev.mapaper.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HistoryEntry(
    val landmarkId: String,
    val filterIndex: Int,
    val timestamp: Long,
    val entryType: HistoryEntryType = HistoryEntryType.VIEW,
    // Light preset at time of visit — for display in HistorySheet (IDS §5.5, PA-07)
    val lightPreset: LightPreset = LightPreset.DAY,
)

@Serializable
enum class HistoryEntryType { VIEW, SAVE }
