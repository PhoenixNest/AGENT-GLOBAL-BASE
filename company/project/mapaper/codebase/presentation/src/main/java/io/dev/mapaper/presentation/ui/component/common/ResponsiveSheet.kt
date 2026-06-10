package io.dev.mapaper.presentation.ui.component.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.SheetTopShape
import io.dev.mapaper.presentation.theme.SidePanelShape
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.util.isExpanded
import io.dev.mapaper.presentation.ui.util.rememberWindowWidthClass

/**
 * Adaptive sheet container that renders the same [body] as either form factor demands
 * (prototype `.bottom-sheet` responsive rules):
 *
 * - **Compact / Medium (`< 840dp`)** — a Material 3 [ModalBottomSheet] with the bespoke
 *   [MapaperSheetHandle] grabber, [SheetTopShape] rounded top, and the [MapaperSheetHeader].
 * - **Expanded (`>= 840dp`, foldable inner screen / tablet)** — a left side-panel that slides in
 *   from the screen edge over a 55%-black scrim: full height, `min(400dp, screenWidth-380dp)` wide,
 *   rounded right edge ([SidePanelShape]) + right hairline border, no drag handle
 *   (prototype `@840dp .bottom-sheet { inset:0; right:auto; transform:translateX(-100%) }`).
 *
 * The shared [body] runs in a [ColumnScope] in both forms, so each sheet exposes its content once.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResponsiveSheet(
    title: String,
    closeContentDescription: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    skipPartiallyExpanded: Boolean = false,
    body: @Composable ColumnScope.() -> Unit,
) {
    val widthClass = rememberWindowWidthClass()
    if (widthClass.isExpanded) {
        SideSheet(
            title = title,
            closeContentDescription = closeContentDescription,
            onDismiss = onDismiss,
            modifier = modifier,
            body = body,
        )
    } else {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            modifier = modifier,
            sheetState = sheetState,
            containerColor = SurfaceS1,
            contentColor = ContentPrimary,
            shape = SheetTopShape,
            dragHandle = { MapaperSheetHandle() },
        ) {
            MapaperSheetHeader(
                title = title,
                closeContentDescription = closeContentDescription,
                onClose = onDismiss,
            )
            body()
        }
    }
}

/** Expanded-mode left side-panel form (>= 840dp). Rendered in a [Popup] so it floats above the map. */
@Composable
private fun SideSheet(
    title: String,
    closeContentDescription: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    body: @Composable ColumnScope.() -> Unit,
) {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    // prototype: width: min(400px, calc(100vw - 380px))
    val panelWidth = minOf(400.dp, (screenWidthDp - 380).dp).coerceAtLeast(280.dp)

    // focusable = true so the back button dismisses and any TextField (Search) can take IME focus.
    Popup(
        alignment = Alignment.TopStart,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Scrim — prototype `.sheet-scrim.active { background: rgba(0,0,0,0.55) }`. Tap to dismiss.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )

            val visibleState = remember { MutableTransitionState(false) }.apply { targetState = true }
            AnimatedVisibility(
                visibleState = visibleState,
                enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(),
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                Column(
                    modifier = modifier
                        .width(panelWidth)
                        .fillMaxHeight()
                        .shadow(elevation = 24.dp, shape = SidePanelShape, clip = false)
                        .clip(SidePanelShape)
                        .background(SurfaceS1)
                        .border(width = 1.dp, color = BorderSubtle, shape = SidePanelShape)
                        // Swallow taps inside the panel so they don't fall through to the scrim.
                        .pointerInput(Unit) { detectTapGestures {} },
                ) {
                    // No drag handle in side-panel mode; clear the status bar (prototype padding-top:52px).
                    Spacer(Modifier.height(40.dp))
                    MapaperSheetHeader(
                        title = title,
                        closeContentDescription = closeContentDescription,
                        onClose = onDismiss,
                    )
                    body()
                }
            }
        }
    }
}
