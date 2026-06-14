package io.dev.mapaper.presentation.ui.component.common

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.SheetTopShape
import io.dev.mapaper.presentation.theme.SidePanelShape
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.ui.util.isExpanded
import io.dev.mapaper.presentation.ui.util.rememberWindowWidthClass

/**
 * Adaptive sheet container that renders the same [body] as either form factor demands
 * (responsive rules):
 *
 * - **Compact / Medium (`< 840dp`)** — a Material 3 [ModalBottomSheet] with the bespoke
 *   [MapaperSheetHandle] grabber, [SheetTopShape] rounded top, and the [MapaperSheetHeader].
 * - **Expanded (`>= 840dp`, foldable inner screen / tablet)** — a left side-panel that slides in
 *   from the screen edge over a 55%-black scrim: full height, `min(400dp, screenWidth-380dp)` wide,
 *   rounded right edge ([SidePanelShape]) + right hairline border, no drag handle
 *   (@840dp).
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
    skipPartiallyExpanded: Boolean = true,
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
        val screenHeightDp = LocalConfiguration.current.screenHeightDp
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)
        val coroutineScope = rememberCoroutineScope()
        // The × close button bypasses Material 3's built-in swipe-dismiss animation path.
        // Calling sheetState.hide() first slides the sheet out, then onDismiss() removes it
        // from composition — giving the close button the same feel as a user swipe.
        val animatedClose: () -> Unit = {
            coroutineScope.launch {
                sheetState.hide()
            }.invokeOnCompletion {
                if (!sheetState.isVisible) onDismiss()
            }
        }
        // MapaperSheetHandle measures ~18dp (padding 10+4 top/bottom around a 4dp pill).
        // Total target sheet surface = screenHeight - 200dp (nameplate safe zone).
        // Subtracting the drag handle from the content area gives the content Box size,
        // so that drag handle + content = screenHeight - 200dp total.
        val contentHeight = (screenHeightDp - 218).dp
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            modifier = modifier,
            sheetState = sheetState,
            containerColor = SurfaceS1,
            contentColor = ContentPrimary,
            shape = SheetTopShape,
            dragHandle = { MapaperSheetHandle() },
        ) {
            // ModalBottomSheet ignores height constraints on its own modifier (it wraps content).
            // Applying heightIn to this inner Box is what actually forces the sheet surface to
            // be nameplate-safe height: short content (detail sheets) no longer exposes the
            // filter strip/dock below, and tall content (landmark list) scrolls within the Box.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = contentHeight, max = contentHeight),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    MapaperSheetHeader(
                        title = title,
                        closeContentDescription = closeContentDescription,
                        onClose = animatedClose,
                    )
                    body()
                }
            }
        }
    }
}

/**
 * Expanded-mode left side-panel form (>= 840dp). Rendered INLINE in the host's edge-to-edge window
 * (not a [androidx.compose.ui.window.Popup]) so the scrim and panel extend under the status and
 * navigation bars — a Popup lives in its own inset-limited window and left an undimmed band over the
 * system bars, breaking the immersive scrim.
 */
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

    // One transition state drives BOTH the enter and the exit so the panel slides out smoothly
    // instead of being yanked from the composition the instant the parent flips its flag. The
    // parent's onDismiss is invoked only after the slide-out has fully played (prototype:
    // `transform: translateX(0) -> translateX(-100%)` over `--t-slow`).
    val visibleState = remember { MutableTransitionState(false) }
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visibleState.targetState = true
        armed = true
    }
    LaunchedEffect(visibleState.isIdle, visibleState.currentState, visibleState.targetState, armed) {
        if (armed && visibleState.isIdle && !visibleState.currentState && !visibleState.targetState) {
            onDismiss()
        }
    }
    // Requests the slide-out; the actual onDismiss fires when the exit animation completes.
    val startDismiss: () -> Unit = { visibleState.targetState = false }

    // Hardware/gesture back dismisses the panel. The Popup that previously hosted this handled back
    // automatically; rendered inline we wire it explicitly so the slide-out still plays.
    BackHandler(enabled = true, onBack = startDismiss)

    // Rendered INLINE in the host's edge-to-edge window so the scrim + panel cover the full screen
    // including the status and navigation bar bands (prototype scrim: inset 0 / 100vh). The save
    // overlay already renders inline for the same reason.
    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim — 55% black (rgba(0,0,0,0.55)); fades in/out with the panel. Tap to dismiss.
        AnimatedVisibility(
            visibleState = visibleState,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = startDismiss,
                    ),
            )
        }

        AnimatedVisibility(
            visibleState = visibleState,
            enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            // Provide the panel's content color so text without an explicit color reads light
            // on the dark surface — matching the compact ModalBottomSheet (which sets
            // contentColor = ContentPrimary). Without this the side panel inherited the
            // default near-black content color in large-screen mode.
            CompositionLocalProvider(LocalContentColor provides ContentPrimary) {
                Column(
                    modifier = modifier
                        .width(panelWidth)
                        .fillMaxHeight()
                        // IDS §2.5 dark-tone shadow: pure-black ambient + spot so neither
                        // component uses the Material default grey tint. clip = false lets the
                        // shadow extend past the element bounds into the scrim area.
                        .shadow(
                            elevation = 24.dp,
                            shape = SidePanelShape,
                            clip = false,
                            ambientColor = Color.Black,
                            spotColor = Color.Black,
                        )
                        .clip(SidePanelShape)
                        .background(SurfaceS1)
                        .border(width = 1.dp, color = BorderSubtle, shape = SidePanelShape)
                        // Content avoids the navigation bar; background still covers full height.
                        .navigationBarsPadding()
                        // Swallow taps inside the panel so they don't fall through to the scrim.
                        .pointerInput(Unit) { detectTapGestures {} },
                ) {
                    // No drag handle in side-panel mode; clear the status bar dynamically.
                    Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                    MapaperSheetHeader(
                        title = title,
                        closeContentDescription = closeContentDescription,
                        onClose = startDismiss,
                    )
                    body()
                }
            }
        }
    }
}
