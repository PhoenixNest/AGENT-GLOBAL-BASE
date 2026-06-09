package io.dev.mapaper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.ui.screen.MapScreen

/**
 * Single Activity — the sole exported Android component (ADR-002, ADR-007, SR-013).
 *
 * All navigation is ModalBottomSheet state hoisting — no NavController for panels (ADR-002).
 * FLAG_SECURE is applied in Phase 4 on the Preview & Crop screen only (ADR-007).
 * Edge-to-edge mode lets MapScreen render beneath the system bars for a fullscreen map experience.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MapaperTheme {
                MapScreen()
            }
        }
    }
}
