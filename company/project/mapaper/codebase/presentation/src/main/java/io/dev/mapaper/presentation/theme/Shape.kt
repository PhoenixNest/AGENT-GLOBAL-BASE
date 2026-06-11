package io.dev.mapaper.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Cartographic Luxe v2.0 corner-radius tokens.
 * Centralised so bespoke components and the responsive layout share identical geometry.
 */

/** Full pill radius (9999px): chips, dock, peek pill, close button. */
val PillShape = RoundedCornerShape(percent = 50)

/** Medium radius (16px): cards, hero images, fact cells. */
val CardShape = RoundedCornerShape(16.dp)

/** Bottom-sheet corner radius (28px). */
val SheetCornerRadiusDp = 28.dp

/** Compact bottom-sheet: rounded top corners only. */
val SheetTopShape = RoundedCornerShape(topStart = SheetCornerRadiusDp, topEnd = SheetCornerRadiusDp)

/** Expanded left side-panel: rounded right edge only (@840dp). */
val SidePanelShape = RoundedCornerShape(topEnd = SheetCornerRadiusDp, bottomEnd = SheetCornerRadiusDp)
