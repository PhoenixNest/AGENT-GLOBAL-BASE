package io.dev.mapaper.domain.model

enum class FilterType {
    ORIGINAL, // Identity (no effect)
    VIVID,
    DRAMA,
    MONO,
    NOIR,
    CINEMATIC,
    FADED,
    WARM,
    COOL,
    SEPIA,
    BLEACH_BYPASS,
    CROSS_PROCESS,
    TILT_SHIFT,
    VIGNETTE;

    companion object {
        val DEFAULT = ORIGINAL
    }
}
