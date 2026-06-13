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
    val mapboxIconId: String = "", // Reserved for a Mapbox marker icon id
    // Extended fields sourced from the JSON
    val brief: String? = null,
    val yearBuilt: Int? = null,
    val architect: String? = null,
    val height: Double? = null,
    val visitorsPerYear: Double? = null,
    val unescoSite: Boolean = false,
    val wikiUrl: String? = null,
)

@Serializable
enum class LandmarkType { country, transportation }

@Serializable
enum class CameraMode { outdoor, indoor }
