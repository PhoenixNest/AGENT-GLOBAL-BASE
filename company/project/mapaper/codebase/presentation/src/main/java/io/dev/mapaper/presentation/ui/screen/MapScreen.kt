package io.dev.mapaper.presentation.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.presentation.theme.BgDeep
import io.dev.mapaper.presentation.ui.component.connectivity.ConnectivityOverlay
import io.dev.mapaper.presentation.ui.component.fab.MapFabStack
import io.dev.mapaper.presentation.ui.component.filter.FilterGrid
import io.dev.mapaper.presentation.ui.component.filter.FilterStrip
import io.dev.mapaper.presentation.ui.component.map.LandmarkBriefCard
import io.dev.mapaper.presentation.ui.component.map.MapboxMapContent
import io.dev.mapaper.presentation.ui.component.map.PeekPill
import io.dev.mapaper.presentation.ui.component.panel.HistorySheet
import io.dev.mapaper.presentation.ui.component.panel.LandmarkDetailSheet
import io.dev.mapaper.presentation.ui.component.panel.LandmarkPanelSheet
import io.dev.mapaper.presentation.ui.component.panel.SearchSheet
import io.dev.mapaper.presentation.ui.component.settings.SettingsSheet
import io.dev.mapaper.presentation.ui.component.tutorial.TutorialOverlay
import io.dev.mapaper.presentation.ui.state.SaveResult
import io.dev.mapaper.presentation.ui.util.WindowWidthClass
import io.dev.mapaper.presentation.ui.util.isExpanded
import io.dev.mapaper.presentation.ui.util.rememberWindowWidthClass
import io.dev.mapaper.presentation.ui.viewmodel.FilterViewModel
import io.dev.mapaper.presentation.ui.viewmodel.LandmarkPanelViewModel
import io.dev.mapaper.presentation.ui.viewmodel.MapViewModel
import io.dev.mapaper.presentation.ui.viewmodel.SaveViewModel
import io.dev.mapaper.presentation.ui.viewmodel.SettingsViewModel

/**
 * Root screen composable (Single Activity — no NavController).
 * Hosts the fullscreen Mapbox canvas, AGSL filter overlay, chrome layer,
 * and all ModalBottomSheet panels. All chrome visibility is hoisted here.
 *
 * Responsive: below 840dp the chrome is bottom-centered (phone / Pixel Fold cover);
 * at >=840dp (foldable inner screen / tablet) it moves to a right control rail and the sheets
 * become left side-panels, mirroring the prototype's `@media (min-width: 840px)` layout.
 */
@Composable
fun MapScreen(
    initialLandmarkId: String? = null,
    mapViewModel: MapViewModel = hiltViewModel(),
    landmarkPanelViewModel: LandmarkPanelViewModel = hiltViewModel(),
    filterViewModel: FilterViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    saveViewModel: SaveViewModel = hiltViewModel(),
) {
    val mapUiState by mapViewModel.uiState.collectAsStateWithLifecycle()
    val tutorialState by mapViewModel.tutorialState.collectAsStateWithLifecycle()
    val filterUiState by filterViewModel.uiState.collectAsStateWithLifecycle()
    val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val saveUiState by saveViewModel.uiState.collectAsStateWithLifecycle()

    // The Android View that hosts the entire Compose hierarchy — needed by PixelCopy to locate
    // the Window surface when capturing the map frame.
    val rootView = LocalView.current

    // Resolve the first landmark to show: the onboarding pick if present, otherwise the last
    // landmark the user viewed (restored from storage). Fires once on entry.
    LaunchedEffect(Unit) {
        mapViewModel.loadInitialLandmark(initialLandmarkId)
    }

    // QA-P2-001: re-evaluate the light preset immediately on foreground resume so
    // users don't wait up to 60 s for the next polling tick — PRD R1 AC#7.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) mapViewModel.onResumed()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // When the save flow begins: hide all chrome so PixelCopy captures only the bare map surface,
    // then wait for the GPU frame to settle before firing the capture (L3 harness boundary —
    // mirrors error_boundary timeout pattern from core-component-00/harness-engineering).
    LaunchedEffect(mapUiState.isSaving) {
        if (mapUiState.isSaving && saveUiState.capturedBitmap == null) {
            mapViewModel.hideChrome()
            // Wait for the chrome + nameplate fade-out to FULLY settle before capturing, so no
            // partially-faded UI bakes into the saved wallpaper. The default fadeOut() is a
            // StiffnessMediumLow spring that only reaches the alpha visibility threshold at ~465ms;
            // 600ms adds frame-timing margin so PixelCopy always reads a clean, chrome-free map.
            delay(600L)
            val landmark = mapUiState.currentLandmark ?: run {
                mapViewModel.cancelSave()
                return@LaunchedEffect
            }
            saveViewModel.captureMap(
                rootView = rootView,
                landmark = landmark,
                filterType = filterUiState.selectedFilter,
            )
        }
    }

    // SEC-P2-003: restore chrome on any SaveResult.Error, regardless of whether a bitmap
    // was captured. Without this fix, a wallpaper-set failure after a successful PixelCopy
    // capture left the chrome permanently hidden with no recovery path for the user.
    LaunchedEffect(saveUiState.saveResult) {
        if (saveUiState.saveResult is SaveResult.Error) {
            saveViewModel.cancelSave()
            mapViewModel.cancelSave()
            mapViewModel.showChrome()
        }
    }

    // Window-size adaptation (prototype breakpoints: 600 / 840 / 1200dp). No new dependency.
    val widthClass = rememberWindowWidthClass()
    val expanded = widthClass.isExpanded
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val railWidth = if (screenWidthDp >= 1200) 400.dp else 360.dp
    val nameplateInset = when {
        !expanded -> 0.dp
        screenWidthDp >= 1200 -> 424.dp
        else -> 384.dp
    }

    // One sheet open at a time
    var showLandmarkPanel by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showLandmarkDetail by remember { mutableStateOf(false) }
    var selectedLandmarkForDetail by remember { mutableStateOf<Landmark?>(null) }

    // Auto-hide parity with the prototype. The Settings ▸ Auto-Hide Controls toggle is the single
    // source of truth (turning it off keeps the chrome shown by default); any open sheet suspends
    // the 5s countdown and forces the chrome visible until it closes.
    LaunchedEffect(settingsUiState.autoHideControls) {
        mapViewModel.setAutoHideEnabled(settingsUiState.autoHideControls)
    }
    val anySheetOpen = showLandmarkPanel || showSearch || showHistory || showSettings || showLandmarkDetail
    LaunchedEffect(anySheetOpen) {
        mapViewModel.onSheetOpenChanged(anySheetOpen)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Treat every finger-down anywhere on the canvas/chrome as an interaction so map
            // gestures (pan, rotate, pinch, filter taps) suspend the auto-hide countdown, which
            // restarts only when the finger lifts. The Initial pass observes without consuming, so
            // Mapbox gestures and Compose clicks still receive the events (prototype isTouching).
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var pressed = false
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val anyPressed = event.changes.any { it.pressed }
                        if (anyPressed && !pressed) {
                            pressed = true
                            mapViewModel.onInteractionStart()
                        } else if (!anyPressed && pressed) {
                            pressed = false
                            mapViewModel.onInteractionEnd()
                        }
                    }
                }
            },
    ) {

        // Map canvas — filter RenderEffect applied inside MapboxMapContent to the map layer only,
        // so the landmark nameplate rendered above MapboxMap is never filtered.
        MapboxMapContent(
            mapUiState = mapUiState,
            settingsUiState = settingsUiState,
            isSaving = mapUiState.isSaving,
            onMapReady = mapViewModel::onMapReady,
            onMapTap = { mapViewModel.showChrome() },
            onLandmarkSelected = mapViewModel::navigateToLandmark,
            onNameplateTap = {
                mapUiState.currentLandmark?.let {
                    selectedLandmarkForDetail = it
                    showLandmarkDetail = true
                }
            },
            nameplateEndInset = nameplateInset,
            shaders = filterViewModel.shaders,
            activeFilter = filterUiState.selectedFilter,
        )

        // Chrome layer: bottom-centered dock on phones, right control rail on
        // the foldable inner screen / tablet (@840dp width breakpoint).
        AnimatedVisibility(
            visible = mapUiState.isChromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (expanded) {
                    ControlRail(
                        railWidth = railWidth,
                        filterViewModel = filterViewModel,
                        onOpenPanel = { showLandmarkPanel = true },
                        onRandomLandmark = mapViewModel::randomLandmark,
                        onSearchLandmarks = { showSearch = true },
                        onSaveWallpaper = mapViewModel::startSave,
                        onHistoryLandmarks = { showHistory = true },
                        onOpenSettings = { showSettings = true },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(railWidth),
                    )
                } else {
                    BottomChrome(
                        medium = widthClass == WindowWidthClass.Medium,
                        filterViewModel = filterViewModel,
                        onOpenPanel = { showLandmarkPanel = true },
                        onRandomLandmark = mapViewModel::randomLandmark,
                        onSearchLandmarks = { showSearch = true },
                        onSaveWallpaper = mapViewModel::startSave,
                        onHistoryLandmarks = { showHistory = true },
                        onOpenSettings = { showSettings = true },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp),
                    )
                }
            }
        }

        // The landmark identity is the full nameplate (rendered on the canvas by MapboxMapContent),
        // matching the prototype where the compact "now" pill is `display: none`.

        // Idle "Landmark Brief" card — shown when chrome is hidden. Full-width bottom on
        // phones; bottom-left constrained panel on the foldable inner screen (@840dp).
        mapUiState.currentLandmark?.let { landmark ->
            val brief = landmark.brief
            if (!brief.isNullOrBlank()) {
                val briefModifier = if (expanded) {
                    Modifier
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(start = 20.dp, bottom = 28.dp)
                        .width(minOf(420.dp, (screenWidthDp - 424).dp))
                } else {
                    // DESIGN-P2-001: IDS v1.1 §S5-A03 — bottom-left pin with max 360dp width.
                    // Previous BottomCenter+fillMaxWidth obscured the map canvas on phones.
                    Modifier
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(start = 20.dp, bottom = 28.dp)
                        .widthIn(max = 360.dp)
                }
                AnimatedVisibility(
                    visible = !mapUiState.isChromeVisible && !mapUiState.isSaving,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = briefModifier,
                ) {
                    LandmarkBriefCard(
                        brief = brief,
                        seed = landmark.id,
                        onDetailsClick = {
                            selectedLandmarkForDetail = landmark
                            showLandmarkDetail = true
                        },
                    )
                }
            }
        }

        // Mapbox attribution + logo are rendered natively by MapboxMapContent (Mapbox ToS) and
        // hidden only during wallpaper capture; the prior custom "© Mapbox · © OpenStreetMap"
        // text chip has been removed per Party A.

        // Connectivity banner — always active, not chrome-gated; kept below the status bar.
        ConnectivityOverlay(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding(),
        )

        // Save+Set overlay — shown only after PixelCopy completes (capturedBitmap != null)
        // to guarantee FLAG_SECURE and the preview UI are never present during the capture.
        AnimatedVisibility(
            visible = mapUiState.isSaving && saveUiState.capturedBitmap != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            PreviewCropScreen(
                bitmap = saveUiState.capturedBitmap,
                selectedTarget = saveUiState.wallpaperTarget,
                isSaving = saveUiState.isSaving,
                saveResult = saveUiState.saveResult,
                landmark = mapUiState.currentLandmark,
                lightPreset = mapUiState.lightPreset,
                expanded = expanded,
                onTargetSelected = saveViewModel::setWallpaperTarget,
                onConfirm = {
                    mapUiState.currentLandmark?.let { landmark ->
                        saveViewModel.confirmSave(landmark, filterUiState.selectedFilter)
                    }
                },
                onSaveToGallery = {
                    mapUiState.currentLandmark?.let { landmark ->
                        saveViewModel.saveToGalleryOnly(landmark, filterUiState.selectedFilter)
                    }
                },
                onCancel = {
                    saveViewModel.cancelSave()
                    mapViewModel.cancelSave()
                    mapViewModel.showChrome()
                },
                onResultConsumed = saveViewModel::clearResult,
            )
        }

        // Tutorial overlay — rendered above the PreviewCropScreen so it is never obscured.
        // TutorialOverlay does NOT have FLAG_SECURE (applies only to PreviewCropScreen).
        TutorialOverlay(
            currentStep = tutorialState.currentStep,
            isVisible = tutorialState.isVisible,
            onClose = mapViewModel::dismissTutorial,
            onBack = mapViewModel::previousTutorialStep,
            onNext = mapViewModel::nextTutorialStep,
            onGotIt = mapViewModel::dismissTutorial,
            onSkip = mapViewModel::dismissTutorial,
        )
    }

    // ModalBottomSheets rendered outside Box so they float above all content
    if (showLandmarkPanel) {
        LandmarkPanelSheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                selectedLandmarkForDetail = landmark
                showLandmarkDetail = true
                showLandmarkPanel = false
            },
            onDismiss = { showLandmarkPanel = false },
        )
    }
    if (showSearch) {
        SearchSheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                selectedLandmarkForDetail = landmark
                showLandmarkDetail = true
                showSearch = false
            },
            onDismiss = { showSearch = false },
        )
    }
    if (showHistory) {
        HistorySheet(
            panelViewModel = landmarkPanelViewModel,
            onLandmarkSelected = { landmark ->
                mapViewModel.navigateToLandmark(landmark)
                showHistory = false
            },
            onDismiss = { showHistory = false },
        )
    }
    if (showSettings) {
        SettingsSheet(
            settingsViewModel = settingsViewModel,
            onDismiss = { showSettings = false },
            onReplayTutorial = {
                showSettings = false
                mapViewModel.replayTutorial()
            },
        )
    }
    selectedLandmarkForDetail?.let { landmark ->
        if (showLandmarkDetail) {
            LandmarkDetailSheet(
                landmark = landmark,
                onNavigateToLandmark = { l ->
                    mapViewModel.navigateToLandmark(l)
                    showLandmarkDetail = false
                    selectedLandmarkForDetail = null
                },
                onDismiss = {
                    showLandmarkDetail = false
                    selectedLandmarkForDetail = null
                },
            )
        }
    }
}

/**
 * Phone / cover-screen chrome (`< 840dp`): peek pill, horizontal filter reel, and the dock,
 * stacked bottom-center. On the Medium bucket (`600..839dp`) the reel is width-capped and the
 * dock buttons bump up, matching the prototype's `@media (min-width: 600px)` rules.
 */
@Composable
private fun BottomChrome(
    medium: Boolean,
    filterViewModel: FilterViewModel,
    onOpenPanel: () -> Unit,
    onRandomLandmark: () -> Unit,
    onSearchLandmarks: () -> Unit,
    onSaveWallpaper: () -> Unit,
    onHistoryLandmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PeekPill(onClick = onOpenPanel)
        Spacer(Modifier.height(8.dp))
        FilterStrip(
            filterViewModel = filterViewModel,
            modifier = if (medium) Modifier.fillMaxWidth().widthIn(max = 560.dp) else Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        MapFabStack(
            onRandomLandmark = onRandomLandmark,
            onSearchLandmarks = onSearchLandmarks,
            onSaveWallpaper = onSaveWallpaper,
            onHistoryLandmarks = onHistoryLandmarks,
            onOpenSettings = onOpenSettings,
            large = medium,
        )
    }
}

/**
 * Foldable inner-screen / tablet chrome (`>= 840dp`): a full-height right control rail with a
 * radial scrim fading into the live map (@840dp). Holds the centered
 * peek pill, a 2-column scrollable [FilterGrid], and the centered dock, bottom-anchored with 14dp gaps.
 */
@Composable
private fun ControlRail(
    railWidth: Dp,
    filterViewModel: FilterViewModel,
    onOpenPanel: () -> Unit,
    onRandomLandmark: () -> Unit,
    onSearchLandmarks: () -> Unit,
    onSaveWallpaper: () -> Unit,
    onHistoryLandmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Peek pill + filter grid honour the prototype's 24/48dp rail insets; the dock spans the full
    // rail width and centers (base 56/64dp buttons — the 64/72dp "large" dock is wider than the
    // 360dp rail and would clip the 5th button, so base size is used here to keep all controls usable).
    Column(
        modifier = modifier
            .drawBehind {
                // Ellipse anchored at the rail's bottom-right corner (CSS radial-gradient at 100% 100%).
                // A plain circular radialGradient stays opaque at the rail's left edge and ends in a
                // hard vertical seam over the map; scaling the X axis by width/height turns the circle
                // into an ellipse whose radii reach the full width and height, so the scrim fades to
                // transparent before the left and top edges and melts smoothly into the live map.
                val corner = Offset(size.width, size.height)
                val scrim = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to BgDeep.copy(alpha = 0.72f),
                        0.28f to BgDeep.copy(alpha = 0.44f),
                        0.56f to BgDeep.copy(alpha = 0.18f),
                        0.80f to Color.Transparent,
                    ),
                    center = corner,
                    radius = size.height,
                )
                scale(scaleX = size.width / size.height, scaleY = 1f, pivot = corner) {
                    drawCircle(brush = scrim, radius = size.height, center = corner)
                }
            }
            // Prototype rail content box: padding 48px(top) 48px(right) 40px(bottom) 24px(left).
            // Applying the horizontal insets on the Column (drawBehind runs before padding, so the
            // scrim still spans the full rail) gives the filter grid + dock one shared content box;
            // the peek pill and dock both center within it — matching the prototype.
            .padding(start = 24.dp, top = 48.dp, end = 48.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Bottom),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PeekPill(
            onClick = onOpenPanel,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        FilterGrid(
            filterViewModel = filterViewModel,
            modifier = Modifier.fillMaxWidth(),
        )
        MapFabStack(
            onRandomLandmark = onRandomLandmark,
            onSearchLandmarks = onSearchLandmarks,
            onSaveWallpaper = onSaveWallpaper,
            onHistoryLandmarks = onHistoryLandmarks,
            onOpenSettings = onOpenSettings,
            modifier = Modifier.fillMaxWidth(),
            fillWidth = true,
        )
    }
}

