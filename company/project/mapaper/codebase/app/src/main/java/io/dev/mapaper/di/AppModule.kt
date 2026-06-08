package io.dev.mapaper.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Root Hilt module installed in the singleton component.
 *
 * Phase 1: Empty stub — satisfies the Hilt component graph without introducing
 * circular dependencies before the data and domain layers are wired.
 *
 * Phase 2 additions: AssetManager provider, DataStore<Preferences> provider,
 * LandmarkRepository binding, FilterRepository binding.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule
