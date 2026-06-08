package io.dev.mapaper.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cartographic Luxe v2.0 palette — locked by CDO Yuki Tanaka-Chen (IDS v1.1)
private val AmberBronze = Color(0xFFE8A74B)
private val AmberBronzeDark = Color(0xFFC4882A)
private val OnPrimary = Color(0xFF1C1208)
private val SurfaceDark = Color(0xFF121212)
private val OnSurface = Color(0xFFE0D8CC)
private val BackgroundDark = Color(0xFF0A0A0A)

private val MapaperColorScheme = darkColorScheme(
    primary = AmberBronze,
    primaryContainer = AmberBronzeDark,
    onPrimary = OnPrimary,
    onPrimaryContainer = OnPrimary,
    surface = SurfaceDark,
    onSurface = OnSurface,
    background = BackgroundDark,
    onBackground = OnSurface,
)

/**
 * Cartographic Luxe v2.0 Material 3 theme (ADR-002, IDS v1.1).
 *
 * Always dark — no light theme variant at v1.0. The map canvas itself enforces
 * a dark aesthetic regardless of system dark-mode setting.
 *
 * Phase 3: Typography (Bonheur Royale, Roboto Mono, Google Sans Flex) will be
 * added to the MaterialTheme call here alongside downloadable font resources.
 */
@Composable
fun MapaperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MapaperColorScheme,
        content = content,
    )
}
