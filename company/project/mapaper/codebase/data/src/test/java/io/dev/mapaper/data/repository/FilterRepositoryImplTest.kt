package io.dev.mapaper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import io.dev.mapaper.domain.model.FilterType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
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

class FilterRepositoryImplTest {

    private lateinit var fakeDataStore: FakeDataStore
    private lateinit var impl: FilterRepositoryImpl

    @BeforeEach
    fun setUp() {
        fakeDataStore = FakeDataStore()
        impl = FilterRepositoryImpl(fakeDataStore)
    }

    @Test
    fun `getActiveFilter returns DEFAULT when no preference is stored`() = runTest {
        val result = impl.getActiveFilter().first()
        assertEquals(FilterType.DEFAULT, result)
    }

    @Test
    fun `setActiveFilter VIVID persists and getActiveFilter emits it`() = runTest {
        impl.setActiveFilter(FilterType.VIVID)
        val result = impl.getActiveFilter().first()
        assertEquals(FilterType.VIVID, result)
    }

    @Test
    fun `setActiveFilter updates stored ordinal index`() = runTest {
        impl.setActiveFilter(FilterType.MONO)
        val first = impl.getActiveFilter().first()
        assertEquals(FilterType.MONO, first)
        impl.setActiveFilter(FilterType.COOL)
        val second = impl.getActiveFilter().first()
        assertEquals(FilterType.COOL, second)
    }

    @Test
    fun `getActiveFilter returns DEFAULT for out-of-range stored index`() = runTest {
        val key = intPreferencesKey("selected_filter_index")
        fakeDataStore.updateData { prefs ->
            val mutable = prefs.toMutablePreferences()
            mutable[key] = 999
            mutable
        }
        val result = impl.getActiveFilter().first()
        assertEquals(FilterType.DEFAULT, result)
    }
}
