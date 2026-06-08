package io.dev.mapaper.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HistoryEntry(
    val landmarkId: String,
    val filterIndex: Int,
    val timestamp: Long,
    val entryType: HistoryEntryType = HistoryEntryType.VIEW,
)

@Serializable
enum class HistoryEntryType { VIEW, SAVE }
