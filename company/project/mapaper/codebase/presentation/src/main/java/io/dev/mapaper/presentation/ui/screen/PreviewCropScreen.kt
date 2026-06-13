package io.dev.mapaper.presentation.ui.screen

import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.domain.model.Landmark
import io.dev.mapaper.domain.model.LightPreset
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BorderStrong
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.CardShape
import io.dev.mapaper.presentation.theme.ContentDisabled
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.OnAmberBronze
import io.dev.mapaper.presentation.theme.PillShape
import io.dev.mapaper.presentation.theme.PrimaryContainer
import io.dev.mapaper.presentation.theme.PrimaryDim
import io.dev.mapaper.presentation.theme.SheetTopShape
import io.dev.mapaper.presentation.theme.SidePanelShape
import io.dev.mapaper.presentation.theme.SurfaceS1
import io.dev.mapaper.presentation.theme.SurfaceS3
import io.dev.mapaper.presentation.ui.component.common.MapaperSheetHandle
import io.dev.mapaper.presentation.ui.component.common.MapaperSheetHeader
import io.dev.mapaper.presentation.ui.state.SaveResult

/**
 * Responsive "Save as Wallpaper" sheet matching the Stage 2 prototype `.save-panel`:
 * a left side panel on large screens (≥840dp) and a bottom sheet on phones, over a 55% scrim.
 * Presents the PixelCopy capture (with an overlaid landmark caption), a vertical wallpaper-target
 * radio group, and the Set Wallpaper / Save to Gallery actions.
 *
 * FLAG_SECURE is applied for the lifetime of this composable (ADR-007 / IDS §5.7) so the captured
 * preview can never leak through system screenshot APIs. The panel is hosted directly inside
 * MapScreen's edge-to-edge Box (a single window), so the flag covers the whole preview surface.
 */
@Composable
fun PreviewCropScreen(
    bitmap: Bitmap?,
    selectedTarget: WallpaperTarget,
    isSaving: Boolean,
    saveResult: SaveResult?,
    landmark: Landmark?,
    lightPreset: LightPreset,
    expanded: Boolean,
    onTargetSelected: (WallpaperTarget) -> Unit,
    onConfirm: () -> Unit,
    onSaveToGallery: () -> Unit,
    onCancel: () -> Unit,
    onResultConsumed: () -> Unit,
) {
    val activity = LocalActivity.current
    val snackbarHostState = remember { SnackbarHostState() }

    // FLAG_SECURE applied for the lifetime of this composable only — not globally.
    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    val successWallpaperMsg = stringResource(R.string.save_success_wallpaper)
    val successGalleryMsg = stringResource(R.string.save_success_gallery)
    val errorMsg = stringResource(R.string.save_error_message)

    LaunchedEffect(saveResult) {
        when (saveResult) {
            is SaveResult.WallpaperSet -> {
                snackbarHostState.showSnackbar(successWallpaperMsg)
                onResultConsumed()
                onCancel()
            }
            is SaveResult.SavedToGallery -> {
                snackbarHostState.showSnackbar(successGalleryMsg)
                onResultConsumed()
                onCancel()
            }
            is SaveResult.Error -> {
                snackbarHostState.showSnackbar(saveResult.message.ifBlank { errorMsg })
                onResultConsumed()
            }
            null -> Unit
        }
    }

    val title = stringResource(R.string.save_preview_title)
    val closeCd = stringResource(R.string.save_cancel_action)

    Box(modifier = Modifier.fillMaxSize()) {
        // Scrim — 55% black (rgba(0,0,0,0.55)); tap outside the panel to cancel.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCancel,
                ),
        )

        if (expanded) {
            // prototype: width: min(400px, calc(100vw - 380px)) — matches the other side sheets.
            val screenWidthDp = LocalConfiguration.current.screenWidthDp
            val panelWidth = minOf(400.dp, (screenWidthDp - 380).dp).coerceAtLeast(280.dp)
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterStart),
            ) {
                Column(
                    modifier = Modifier
                        .width(panelWidth)
                        .fillMaxHeight()
                        .clip(SidePanelShape)
                        .background(SurfaceS1)
                        .border(width = 1.dp, color = BorderSubtle, shape = SidePanelShape)
                        .pointerInput(Unit) { detectTapGestures {} },
                ) {
                    Spacer(Modifier.height(40.dp))
                    MapaperSheetHeader(title = title, closeContentDescription = closeCd, onClose = onCancel)
                    SavePanelBody(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        bitmap = bitmap,
                        selectedTarget = selectedTarget,
                        isSaving = isSaving,
                        landmark = landmark,
                        lightPreset = lightPreset,
                        onTargetSelected = onTargetSelected,
                        onConfirm = onConfirm,
                        onSaveToGallery = onSaveToGallery,
                    )
                }
                // Dark-tone drop shadow to the right (prototype `box-shadow: 8px 0 40px rgba(0,0,0,0.5)`).
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent),
                            ),
                        ),
                )
            }
        } else {
            val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.92f).dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxSheetHeight)
                    .align(Alignment.BottomCenter)
                    .clip(SheetTopShape)
                    .background(SurfaceS1)
                    .pointerInput(Unit) { detectTapGestures {} },
            ) {
                MapaperSheetHandle()
                MapaperSheetHeader(title = title, closeContentDescription = closeCd, onClose = onCancel)
                SavePanelBody(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    bitmap = bitmap,
                    selectedTarget = selectedTarget,
                    isSaving = isSaving,
                    landmark = landmark,
                    lightPreset = lightPreset,
                    onTargetSelected = onTargetSelected,
                    onConfirm = onConfirm,
                    onSaveToGallery = onSaveToGallery,
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun SavePanelBody(
    bitmap: Bitmap?,
    selectedTarget: WallpaperTarget,
    isSaving: Boolean,
    landmark: Landmark?,
    lightPreset: LightPreset,
    onTargetSelected: (WallpaperTarget) -> Unit,
    onConfirm: () -> Unit,
    onSaveToGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = bitmap != null && !isSaving

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
    ) {
        // Captured map preview — full width, capped at 280dp tall (prototype `.save-preview`).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(CardShape)
                .background(SurfaceS3)
                .border(1.dp, BorderSubtle, CardShape),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.save_preview_bitmap_description),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Landmark caption overlaid on a bottom gradient (prototype `.save-preview-label`).
                landmark?.let { l ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                ),
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = "${l.name} · ${l.city} · ${lightPreset.name.lowercase()}",
                            color = ContentPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = AmberBronze, strokeWidth = 2.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.save_capturing),
                        color = ContentSecondary,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.save_target_label).uppercase(),
            color = ContentSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
        )

        Spacer(Modifier.height(10.dp))

        // Vertical wallpaper-target radios (prototype `.save-target-options` / `.save-radio`).
        val options = listOf(
            Triple(WallpaperTarget.BOTH, R.string.save_target_both, true),
            Triple(WallpaperTarget.HOME, R.string.save_target_home, false),
            Triple(WallpaperTarget.LOCK, R.string.save_target_lock, false),
        )
        options.forEachIndexed { index, (target, labelRes, recommended) ->
            if (index > 0) Spacer(Modifier.height(8.dp))
            val isSelected = target == selectedTarget
            val label = stringResource(labelRes)
            SaveRadioRow(
                isSelected = isSelected,
                label = label,
                recommended = recommended,
                contentDescription = if (isSelected) {
                    stringResource(R.string.save_target_chip_selected, label)
                } else {
                    stringResource(R.string.save_target_chip_description, label)
                },
                onClick = { onTargetSelected(target) },
            )
        }

        Spacer(Modifier.height(24.dp))

        // Primary CTA — Set Wallpaper (prototype `.btn-primary`: full-pill, 52dp, amber).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(PillShape)
                .background(if (enabled) AmberBronze else PrimaryContainer)
                .semantics { role = Role.Button }
                .clickable(enabled = enabled, onClick = onConfirm),
            contentAlignment = Alignment.Center,
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = OnAmberBronze,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    text = stringResource(R.string.save_confirm_action).uppercase(),
                    color = if (enabled) OnAmberBronze else ContentSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    fontSize = 14.sp,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Secondary CTA — Save to Gallery (prototype `.btn-secondary`: full-pill, 48dp, outlined).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(PillShape)
                .border(
                    width = 1.5.dp,
                    color = if (enabled) BorderStrong else BorderSubtle,
                    shape = PillShape,
                )
                .semantics { role = Role.Button }
                .clickable(enabled = enabled, onClick = onSaveToGallery),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.save_to_gallery_action).uppercase(),
                color = if (enabled) ContentPrimary else ContentDisabled,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                fontSize = 14.sp,
            )
        }
    }
}

/**
 * Single wallpaper-target radio row: a circular radio dot, the option label, and an optional
 * "Recommended" badge. Selected rows use the amber border + primary-dim fill (prototype `.save-radio`).
 */
@Composable
private fun SaveRadioRow(
    isSelected: Boolean,
    label: String,
    recommended: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CardShape)
            .background(if (isSelected) PrimaryDim else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (isSelected) AmberBronze else BorderStrong,
                shape = CardShape,
            )
            .semantics {
                this.contentDescription = contentDescription
                role = Role.RadioButton
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (isSelected) AmberBronze else BorderStrong,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(AmberBronze),
                )
            }
        }
        Text(
            text = label,
            color = ContentPrimary,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
        if (recommended) {
            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(AmberBronze.copy(alpha = 0.18f))
                    .border(width = 1.dp, color = AmberBronze.copy(alpha = 0.45f), shape = PillShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = stringResource(R.string.save_target_recommended).uppercase(),
                    color = AmberBronze,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                )
            }
        }
    }
}
