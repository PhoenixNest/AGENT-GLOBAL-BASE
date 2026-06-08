package io.dev.mapaper.domain.repository

import io.dev.mapaper.domain.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun getHistory(): Flow<List<HistoryEntry>>
    suspend fun addEntry(entry: HistoryEntry)
    suspend fun clearHistory()
}
