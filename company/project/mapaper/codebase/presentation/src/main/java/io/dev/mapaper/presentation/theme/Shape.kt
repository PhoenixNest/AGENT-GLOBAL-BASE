package io.dev.mapaper.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Cartographic Luxe v2.0 corner-radius tokens (IDS v1.1 — prototype `:root` --r-* scale).
 * Centralised so bespoke components and the responsive layout share identical geometry.
 */

/** --r-full (9999px): pills — chips, dock, peek pill, close button. */
val PillShape = RoundedCornerShape(percent = 50)

/** --r-md (16px): cards, hero images, fact cells. */
val CardShape = RoundedCornerShape(16.dp)

/** Bottom-sheet corner radius (--r-xl 28px). */
val SheetCornerRadiusDp = 28.dp

/** Compact bottom-sheet: rounded top corners only (IDS .bottom-sheet). */
val SheetTopShape = RoundedCornerShape(topStart = SheetCornerRadiusDp, topEnd = SheetCornerRadiusDp)

/** Expanded left side-panel: rounded right edge only (IDS .bottom-sheet @840dp). */
val SidePanelShape = RoundedCornerShape(topEnd = SheetCornerRadiusDp, bottomEnd = SheetCornerRadiusDp)
