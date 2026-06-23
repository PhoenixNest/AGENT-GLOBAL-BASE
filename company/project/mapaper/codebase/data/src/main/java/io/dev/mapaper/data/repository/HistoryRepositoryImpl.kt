package io.dev.mapaper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import io.dev.mapaper.data.di.DataModule.HISTORY_JSON
import io.dev.mapaper.domain.model.HistoryEntry
import io.dev.mapaper.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
) : HistoryRepository {

    override fun getHistory(): Flow<List<HistoryEntry>> =
        dataStore.data.map { prefs ->
            prefs[HISTORY_JSON]?.let { json.decodeFromString<List<HistoryEntry>>(it) }
                ?.distinctBy { it.landmarkId }
                ?: emptyList()
        }

    // FIFO cap: newest first, evict duplicates, limit to 200
    override suspend fun addEntry(entry: HistoryEntry) {
        dataStore.edit { prefs ->
            val current = prefs[HISTORY_JSON]
                ?.let { json.decodeFromString<List<HistoryEntry>>(it) }
                ?: emptyList()
            val filtered = current.filter { it.landmarkId != entry.landmarkId }
            val updated = (listOf(entry) + filtered).take(200)
            prefs[HISTORY_JSON] = json.encodeToString(updated)
        }
    }

    override suspend fun clearHistory() {
        dataStore.edit { it.remove(HISTORY_JSON) }
    }
}
