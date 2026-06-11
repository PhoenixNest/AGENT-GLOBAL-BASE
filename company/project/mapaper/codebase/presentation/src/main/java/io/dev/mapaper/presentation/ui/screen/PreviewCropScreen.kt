package io.dev.mapaper.presentation.ui.screen

import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.presentation.R
import io.dev.mapaper.presentation.theme.AmberBronze
import io.dev.mapaper.presentation.theme.BgDeep
import io.dev.mapaper.presentation.theme.BorderStrong
import io.dev.mapaper.presentation.theme.BorderSubtle
import io.dev.mapaper.presentation.theme.ContentPrimary
import io.dev.mapaper.presentation.theme.ContentSecondary
import io.dev.mapaper.presentation.theme.GlassOverlay
import io.dev.mapaper.presentation.theme.PrimaryContainer
import io.dev.mapaper.presentation.theme.SurfaceS2
import io.dev.mapaper.presentation.theme.SurfaceS3
import io.dev.mapaper.presentation.ui.state.SaveResult

/**
 * Fullscreen overlay presenting the PixelCopy capture for user review before committing a
 * wallpaper write. FLAG_SECURE is applied for the lifetime of this composable (ADR-007) to
 * prevent screenshots of the preview from leaking via system screenshot APIs.
 *
 * Shown as an in-stack overlay (no NavController — ADR-002) rendered directly inside MapScreen's
 * Box, above all chrome, while the composable is in the tree.
 */
@Composable
fun PreviewCropScreen(
    bitmap: Bitmap?,
    selectedTarget: WallpaperTarget,
    isSaving: Boolean,
    saveResult: SaveResult?,
    onTargetSelected: (WallpaperTarget) -> Unit,
    onConfirm: () -> Unit,
    onSaveToGallery: () -> Unit,
    onCancel: () -> Unit,
    onResultConsumed: () -> Unit,
) {
    val activity = LocalActivity.current
    val snackbarHostState = remember { SnackbarHostState() }

    // ADR-007: FLAG_SECURE applied for the lifetime of this composable only — not globally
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(48.dp))

            Text(
                text = stringResource(R.string.save_preview_title).uppercase(),
                color = ContentPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )

            Spacer(Modifier.height(24.dp))

            // Captured map preview — phone-aspect-ratio crop (9:19.5 ≈ portrait device)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 19.5f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceS2)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.save_preview_bitmap_description),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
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

            Spacer(Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.save_target_label).uppercase(),
                color = ContentSecondary,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))

            WallpaperTargetPicker(
                selected = selectedTarget,
                onSelected = onTargetSelected,
            )

            Spacer(Modifier.height(32.dp))

            // Primary CTA — Set Wallpaper
            Button(
                onClick = onConfirm,
                enabled = bitmap != null && !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberBronze,
                    contentColor = BgDeep,
                    disabledContainerColor = PrimaryContainer,
                    disabledContentColor = ContentSecondary,
                ),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = BgDeep,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.save_confirm_action).uppercase(),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontSize = 13.sp,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Secondary CTA — Save to Gallery only (no wallpaper write)
            TextButton(
                onClick = onSaveToGallery,
                enabled = bitmap != null && !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = AmberBronze,
                    disabledContentColor = ContentSecondary,
                ),
            ) {
                Text(
                    text = stringResource(R.string.save_to_gallery_action).uppercase(),
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    fontSize = 12.sp,
                )
            }

            Spacer(Modifier.height(4.dp))

            TextButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ContentSecondary,
                ),
            ) {
                Text(
                    text = stringResource(R.string.save_cancel_action).uppercase(),
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

/**
 * Three-chip horizontal target selector (Home / Lock / Home+Lock).
 * Active chip uses AmberBronze fill; idle chip uses SurfaceS3 with a subtle border.
 */
@Composable
private fun WallpaperTargetPicker(
    selected: WallpaperTarget,
    onSelected: (WallpaperTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf(
        WallpaperTarget.HOME to R.string.save_target_home,
        WallpaperTarget.LOCK to R.string.save_target_lock,
        WallpaperTarget.BOTH to R.string.save_target_both,
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (target, labelRes) ->
            val isSelected = target == selected
            val targetLabel = stringResource(labelRes)
            val targetCD = if (isSelected) {
                stringResource(R.string.save_target_chip_selected, targetLabel)
            } else {
                stringResource(R.string.save_target_chip_description, targetLabel)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) AmberBronze else SurfaceS3)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) AmberBronze else BorderStrong,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .semantics {
                        contentDescription = targetCD
                        role = Role.Button
                    }
                    .clickable { onSelected(target) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = targetLabel,
                    color = if (isSelected) BgDeep else ContentPrimary,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}
