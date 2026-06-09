package io.dev.mapaper.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Landmark(
    val id: String,
    @SerialName("name_en") val nameEn: String,
    val name: String,
    val type: LandmarkType,
    val country: String,
    val city: String,
    val lat: Double,
    val lng: Double,
    val zoom: Double,
    val pitch: Double,
    val bearing: Double,
    val cameraMode: CameraMode,
    val featured: Boolean,
    val mapboxIconId: String = "", // Q-LM-1: populate in Phase 5 spike
    // Extended fields sourced from the JSON (§2.3 data expansion, Stage 2)
    val brief: String? = null,
    val yearBuilt: Int? = null,
    val architect: String? = null,
    val height: Double? = null,
    val visitorsPerYear: Double? = null,
    val unescoSite: Boolean = false,
)

@Serializable
enum class LandmarkType { country, transportation }

@Serializable
enum class CameraMode { outdoor, indoor }
