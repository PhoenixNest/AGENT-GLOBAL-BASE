package io.dev.mapaper.presentation.theme

import androidx.compose.ui.graphics.Color
import io.dev.mapaper.domain.model.FilterType

/** Cartographic Luxe v2.0 color palette (IDS v1.1 §2.1, CDO Yuki Tanaka-Chen). */
val AmberBronze = Color(0xFFE8A74B)         // mp-primary
val PrimaryContainer = Color(0xFF3D2500)    // mp-primary-container (IDS §2.1 — fixed from AmberBronzeDark)
val OnAmberBronze = Color(0xFF1A0900)       // mp-on-primary

val BgDeep = Color(0xFF0B0B0D)             // mp-bg
val SurfaceS1 = Color(0xFF131316)          // mp-s1 — ModalBottomSheet background
val SurfaceS2 = Color(0xFF1B1B1F)          // mp-s2 — card surface
val SurfaceS3 = Color(0xFF222227)          // mp-s3 — elevated card
val SurfaceS4 = Color(0xFF2C2C32)          // mp-s4 — chip hover
val GlassOverlay = Color(0xE1131316)       // mp-glass — filter reel, action dock (88 % opacity)

val ContentPrimary = Color(0xFFEAE8E3)     // mp-c1 — primary text
val ContentSecondary = Color(0xFF9A9893)   // mp-c2 — secondary / disabled text
val ContentDisabled = Color(0xFF5C5A58)    // mp-c3 — empty-state placeholder

// Derived token: semi-transparent amber for selected-chip state (IDS §3.4 state-selected)
val ChipSelectedBackground = Color(0x33E8A74B) // rgba(232,167,75,0.20)

// Section-header divider rule (IDS .section-header::after — --mp-primary-border)
val PrimaryBorder = Color(0x59E8A74B)       // rgba(232,167,75,0.35)

// Active filter-chip fill (IDS .filter-chip.active — --mp-primary-dim)
val PrimaryDim = Color(0x2EE8A74B)          // rgba(232,167,75,0.18)

// Neutral hairline borders (IDS --mp-border / --mp-border-2) — chips, dock, sheets, toggles
val BorderSubtle = Color(0x1AEAE8E3)        // rgba(234,232,227,0.10)
val BorderStrong = Color(0x33EAE8E3)        // rgba(234,232,227,0.20)

// Cool accent for cool-temperature filter chips (IDS .filter-chip.active-cool — --mp-blue)
val Blue = Color(0xFF7EB8D4)                // mp-blue
val BlueDim = Color(0x267EB8D4)             // rgba(126,184,212,0.15)

// Deep glass (bg-based, 88% opacity) — peek pill / ambient overlays (IDS --mp-glass)
val GlassDeep = Color(0xE10B0B0D)           // rgba(11,11,13,0.88)

/** Dominant swatch color for each filter chip dot (IDS §3.4 — 8dp circle per chip). */
fun filterSwatchColor(filter: FilterType): Color = when (filter) {
    FilterType.ORIGINAL      -> Color(0xFFEAE8E3) // neutral / identity
    FilterType.WARM          -> Color(0xFFE8A74B) // amber warm
    FilterType.CINEMATIC     -> Color(0xFF4A7FB5) // deep blue
    FilterType.CROSS_PROCESS -> Color(0xFF4CAF50) // vivid green
    FilterType.FADED         -> Color(0xFF9E9E9E) // desaturated grey
    FilterType.VIVID         -> Color(0xFFE91E63) // magenta vivid
    FilterType.DRAMA         -> Color(0xFF7B1FA2) // deep purple
    FilterType.SEPIA         -> Color(0xFF8D6E63) // sepia brown
    FilterType.BLEACH_BYPASS -> Color(0xFFB0BEC5) // silver/muted
    FilterType.TILT_SHIFT    -> Color(0xFF80DEEA) // teal blur
    FilterType.VIGNETTE      -> Color(0xFF37474F) // very dark
    FilterType.MONO          -> Color(0xFFEEEEEE) // near-white
    FilterType.NOIR          -> Color(0xFF424242) // near-black
    FilterType.COOL          -> Color(0xFF448AFF) // cool blue
}
