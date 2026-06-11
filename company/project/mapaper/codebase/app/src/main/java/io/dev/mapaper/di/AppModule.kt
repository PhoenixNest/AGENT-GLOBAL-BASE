package io.dev.mapaper.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Root Hilt module installed in the singleton component.
 *
 * Currently an empty stub that anchors the singleton component graph. Concrete providers
 * (AssetManager, DataStore<Preferences>, and the repository bindings) live in the data-layer
 * Hilt modules.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule
