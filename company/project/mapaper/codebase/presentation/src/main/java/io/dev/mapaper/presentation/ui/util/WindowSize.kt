package io.dev.mapaper.presentation.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration

/**
 * Window width buckets mirroring the Phase-2 prototype breakpoints (prototype.html media queries):
 * - [Compact]  `< 600dp`   — phones / Pixel Fold cover screen: bottom-centered chrome.
 * - [Medium]   `600..839dp` — large phones / small tablets: compact layout with size bumps.
 * - [Expanded] `>= 840dp`  — foldable inner screen / tablets: right control rail + left side-panel sheets.
 *
 * Derived purely from [LocalConfiguration]; intentionally avoids the
 * `material3-window-size-class` / `material3-adaptive` artifacts so no new dependency is introduced
 * (keeps the project inside the Stage 3 Technology Decision Lock — no ADR re-entry).
 */
enum class WindowWidthClass { Compact, Medium, Expanded }

@Composable
@ReadOnlyComposable
fun rememberWindowWidthClass(): WindowWidthClass {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp >= 840 -> WindowWidthClass.Expanded
        widthDp >= 600 -> WindowWidthClass.Medium
        else -> WindowWidthClass.Compact
    }
}

/** True for the side-panel / control-rail layout (`>= 840dp`). */
val WindowWidthClass.isExpanded: Boolean get() = this == WindowWidthClass.Expanded
