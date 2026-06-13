package io.dev.mapaper.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import io.dev.mapaper.domain.model.FilterType

/** Cartographic Luxe v2.0 color palette. */
val AmberBronze = Color(0xFFE8A74B)         // Primary amber accent
val PrimaryContainer = Color(0xFF3D2500)    // Primary container tint
val OnAmberBronze = Color(0xFF1A0900)       // Foreground on the amber accent

val BgDeep = Color(0xFF0B0B0D)             // App background
val SurfaceS1 = Color(0xFF131316)          // Surface 1 — ModalBottomSheet background
val SurfaceS2 = Color(0xFF1B1B1F)          // Surface 2 — card surface
val SurfaceS3 = Color(0xFF222227)          // Surface 3 — elevated card
val SurfaceS4 = Color(0xFF2C2C32)          // Surface 4 — chip hover
val GlassOverlay = Color(0xE1131316)       // Glass overlay — filter reel, action dock (88% opacity)

val ContentPrimary = Color(0xFFEAE8E3)     // Primary text
val ContentSecondary = Color(0xFF9A9893)   // Secondary / disabled text
val ContentDisabled = Color(0xFF5C5A58)    // Empty-state placeholder

// Semi-transparent amber for the selected-chip state
val ChipSelectedBackground = Color(0x33E8A74B) // rgba(232,167,75,0.20)

// Section-header divider rule
val PrimaryBorder = Color(0x59E8A74B)       // rgba(232,167,75,0.35)

// Active filter-chip fill
val PrimaryDim = Color(0x2EE8A74B)          // rgba(232,167,75,0.18)

// Neutral hairline borders — chips, dock, sheets, toggles
val BorderSubtle = Color(0x1AEAE8E3)        // rgba(234,232,227,0.10)
val BorderStrong = Color(0x33EAE8E3)        // rgba(234,232,227,0.20)

// Cool accent for cool-temperature filter chips
val Blue = Color(0xFF7EB8D4)                // Cool blue base
val BlueDim = Color(0x267EB8D4)             // rgba(126,184,212,0.15)

// Deep glass (bg-based, 88% opacity) — peek pill / ambient overlays
val GlassDeep = Color(0xE10B0B0D)           // rgba(11,11,13,0.88)

/**
 * Dominant swatch color for each filter chip dot (10dp circle per chip).
 * Values mirror the prototype `FILTERS[].dot` exactly. The three filters whose prototype dot is a
 * gradient (Cinematic, Tilt-Shift, Vignette) return a representative solid here and a true gradient
 * via [filterSwatchBrush].
 */
fun filterSwatchColor(filter: FilterType): Color = when (filter) {
    FilterType.ORIGINAL      -> Color(0xFF9A9893) // prototype #9A9893
    FilterType.WARM          -> Color(0xFFE8A74B) // prototype #E8A74B
    FilterType.CINEMATIC     -> Color(0xFF005C80) // teal end of the prototype gradient
    FilterType.CROSS_PROCESS -> Color(0xFFF5D060) // prototype #F5D060 (yellow, not green)
    FilterType.FADED         -> Color(0xFFC8A0C0) // prototype #C8A0C0 (mauve, not grey)
    FilterType.VIVID         -> Color(0xFF4040E8) // prototype #4040E8 (blue, not magenta)
    FilterType.DRAMA         -> Color(0xFF484840) // prototype #484840 (dark olive, not purple)
    FilterType.SEPIA         -> Color(0xFFC09050) // prototype #C09050
    FilterType.BLEACH_BYPASS -> Color(0xFFC0C0B0) // prototype #C0C0B0
    FilterType.TILT_SHIFT    -> Color(0xFFC0C0C0) // silver mid of the prototype gradient
    FilterType.VIGNETTE      -> Color(0xFF808070) // olive centre of the prototype gradient
    FilterType.MONO          -> Color(0xFF808078) // prototype #808078
    FilterType.NOIR          -> Color(0xFF282820) // prototype #282820
    FilterType.COOL          -> Color(0xFF60A0D0) // prototype #60A0D0
}

/**
 * Gradient swatch for the three filters whose prototype dot is a CSS gradient; null for the rest
 * (which use the solid [filterSwatchColor]).
 *   - Cinematic: `linear-gradient(135deg, #005C80, #E85000)` (teal → orange)
 *   - Tilt-Shift: `linear-gradient(to bottom, #303030, #C0C0C0, #303030)` (dark → silver → dark)
 *   - Vignette: `radial-gradient(circle, #808070, #101010)` (olive → near-black)
 */
fun filterSwatchBrush(filter: FilterType): Brush? = when (filter) {
    FilterType.CINEMATIC -> Brush.linearGradient(listOf(Color(0xFF005C80), Color(0xFFE85000)))
    FilterType.TILT_SHIFT -> Brush.verticalGradient(
        listOf(Color(0xFF303030), Color(0xFFC0C0C0), Color(0xFF303030)),
    )
    FilterType.VIGNETTE -> Brush.radialGradient(listOf(Color(0xFF808070), Color(0xFF101010)))
    else -> null
}
