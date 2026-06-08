package io.dev.mapaper.domain.model

data class CameraParams(
    val lat: Double,
    val lng: Double,
    val zoom: Double,
    val pitch: Double,
    val bearing: Double,
    val cameraMode: CameraMode,
)
