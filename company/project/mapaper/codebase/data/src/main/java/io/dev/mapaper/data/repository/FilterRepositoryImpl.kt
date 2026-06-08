package io.dev.mapaper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import io.dev.mapaper.data.di.DataModule.SELECTED_FILTER_INDEX
import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : FilterRepository {

    override fun getActiveFilter(): Flow<FilterType> =
        dataStore.data.map { prefs ->
            val index = prefs[SELECTED_FILTER_INDEX] ?: 0
            FilterType.entries.getOrElse(index) { FilterType.DEFAULT }
        }

    override suspend fun setActiveFilter(filter: FilterType) {
        dataStore.edit { it[SELECTED_FILTER_INDEX] = filter.ordinal }
    }
}
