package io.dev.mapaper.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/** Cartographic Luxe v2.0 Material 3 dark color scheme (IDS v1.1 §2.1, ADR-002). */
internal val MapaperColorScheme = darkColorScheme(
    primary = AmberBronze,
    primaryContainer = PrimaryContainer,
    onPrimary = OnAmberBronze,
    onPrimaryContainer = OnAmberBronze,
    // MTR-08: selected FilterChip state (country + light-preset chips) must read as the amber
    // accent, not the default M3 lavender. M3 FilterChip selected colors derive from these.
    secondaryContainer = ChipSelectedBackground,
    onSecondaryContainer = AmberBronze,
    surface = SurfaceS1,
    onSurface = ContentPrimary,
    background = BgDeep,
    onBackground = ContentPrimary,
)

/**
 * Cartographic Luxe v2.0 Material 3 theme (ADR-002, IDS v1.1).
 *
 * Always dark — no light-mode variant at v1.0. The Mapbox Standard canvas enforces
 * a dark aesthetic independently of the system dark-mode setting.
 *
 * Phase 3: Typography (Bonheur Royale / Roboto Mono / Google Sans Flex) wired in via [MapaperTypography].
 */
@Composable
fun MapaperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MapaperColorScheme,
        typography = MapaperTypography,
        content = content,
    )
}
