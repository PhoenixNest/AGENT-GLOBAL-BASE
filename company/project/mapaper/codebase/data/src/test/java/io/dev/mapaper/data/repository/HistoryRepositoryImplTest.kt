package io.dev.mapaper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import io.dev.mapaper.domain.model.HistoryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private class FakeDataStore : DataStore<Preferences> {
    private val _data = MutableStateFlow<Preferences>(mutablePreferencesOf())
    override val data: Flow<Preferences> = _data
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val newData = transform(_data.value)
        _data.value = newData
        return newData
    }
}

class HistoryRepositoryImplTest {

    private lateinit var fakeDataStore: FakeDataStore
    private lateinit var impl: HistoryRepositoryImpl
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @BeforeEach
    fun setUp() {
        fakeDataStore = FakeDataStore()
        impl = HistoryRepositoryImpl(fakeDataStore, json)
    }

    @Test
    fun `getHistory returns empty list when store is empty`() = runTest {
        val result = impl.getHistory().first()
        assertEquals(emptyList<HistoryEntry>(), result)
    }

    @Test
    fun `addEntry stores single entry and getHistory emits it`() = runTest {
        val entry = HistoryEntry(landmarkId = "CL-001", filterIndex = 0, timestamp = 1L)
        impl.addEntry(entry)
        val result = impl.getHistory().first()
        assertEquals(1, result.size)
        assertEquals(entry, result[0])
    }

    @Test
    fun `addEntry preserves newest first ordering`() = runTest {
        val entryA = HistoryEntry(landmarkId = "CL-001", filterIndex = 0, timestamp = 1L)
        val entryB = HistoryEntry(landmarkId = "CL-002", filterIndex = 0, timestamp = 2L)
        impl.addEntry(entryA)
        impl.addEntry(entryB)
        val result = impl.getHistory().first()
        assertEquals(2, result.size)
        assertEquals(entryB, result[0])
        assertEquals(entryA, result[1])
    }

    @Test
    fun `addEntry at 200 entries does not evict`() = runTest {
        repeat(200) { i ->
            impl.addEntry(
                HistoryEntry(
                    landmarkId = "CL-${(i + 1).toString().padStart(3, '0')}",
                    filterIndex = 0,
                    timestamp = (i + 1).toLong(),
                )
            )
        }
        val result = impl.getHistory().first()
        assertEquals(200, result.size)
        assertTrue(result.any { it.landmarkId == "CL-001" })
    }

    @Test
    fun `addEntry at 201 entries evicts oldest`() = runTest {
        repeat(201) { i ->
            impl.addEntry(
                HistoryEntry(
                    landmarkId = "CL-${(i + 1).toString().padStart(3, '0')}",
                    filterIndex = 0,
                    timestamp = (i + 1).toLong(),
                )
            )
        }
        val result = impl.getHistory().first()
        assertEquals(200, result.size)
        assertFalse(result.any { it.landmarkId == "CL-001" })
    }

    @Test
    fun `clearHistory removes all entries`() = runTest {
        repeat(3) { i ->
            impl.addEntry(HistoryEntry(landmarkId = "CL-00${i + 1}", filterIndex = 0, timestamp = (i + 1).toLong()))
        }
        impl.clearHistory()
        val result = impl.getHistory().first()
        assertEquals(emptyList<HistoryEntry>(), result)
    }
}
