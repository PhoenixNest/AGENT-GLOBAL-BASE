package io.dev.mapaper.data.source

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.dev.mapaper.domain.model.Landmark
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LandmarkJsonDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
) {
    // Lazy load - parses once on first access. ~5-15 ms cold (ADR-004 Consequences)
    val landmarks: List<Landmark> by lazy {
        context.assets.open("landmarks.json").use { stream ->
            // Strip UTF-8 BOM if present - Windows tools sometimes write it
            val raw = stream.readBytes().decodeToString().trimStart('﻿')
            json.decodeFromString<List<Landmark>>(raw)
        }
    }
}