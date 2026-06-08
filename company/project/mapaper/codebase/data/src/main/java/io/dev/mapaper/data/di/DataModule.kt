package io.dev.mapaper.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import io.dev.mapaper.data.repository.FilterRepositoryImpl
import io.dev.mapaper.data.repository.HistoryRepositoryImpl
import io.dev.mapaper.data.repository.LandmarkRepositoryImpl
import io.dev.mapaper.data.repository.SettingsRepositoryImpl
import io.dev.mapaper.domain.repository.FilterRepository
import io.dev.mapaper.domain.repository.HistoryRepository
import io.dev.mapaper.domain.repository.LandmarkRepository
import io.dev.mapaper.domain.repository.SettingsRepository
import io.dev.mapaper.domain.usecase.landmark.GetRandomLandmarkUseCase
import kotlinx.serialization.json.Json
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("mapaper_prefs")

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext ctx: Context): DataStore<Preferences> = ctx.dataStore

    // Preference keys — internal to :data repositories
    internal val SELECTED_FILTER_INDEX = intPreferencesKey("selected_filter_index")
    internal val TELEMETRY_ENABLED = booleanPreferencesKey("telemetry_enabled")
    internal val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    internal val WALLPAPER_TARGET = stringPreferencesKey("wallpaper_target")
    internal val HISTORY_JSON = stringPreferencesKey("history_json")
    internal val LAST_LANDMARK_ID = stringPreferencesKey("last_landmark_id")
    internal val RANDOM_WINDOW_JSON = stringPreferencesKey("random_window_json")
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DataBindingsModule {

    @Binds
    @Singleton
    abstract fun bindLandmarkRepository(impl: LandmarkRepositoryImpl): LandmarkRepository

    @Binds
    @Singleton
    abstract fun bindFilterRepository(impl: FilterRepositoryImpl): FilterRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository
}

// GetRandomLandmarkUseCase is @ViewModelScoped to preserve its N=60 sliding window
// per ViewModel lifecycle. This scope cannot be declared in :domain (Android-free module).
@Module
@InstallIn(dagger.hilt.android.components.ViewModelComponent::class)
abstract class ViewModelScopedModule {

    @Binds
    @ViewModelScoped
    abstract fun bindGetRandomLandmarkUseCase(impl: GetRandomLandmarkUseCase): GetRandomLandmarkUseCase
}
