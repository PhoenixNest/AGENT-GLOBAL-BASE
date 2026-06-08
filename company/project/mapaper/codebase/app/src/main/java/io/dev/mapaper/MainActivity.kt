package io.dev.mapaper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import io.dev.mapaper.presentation.theme.MapaperTheme

/**
 * Single Activity — the sole exported Android component (ADR-002, ADR-007, SR-013).
 *
 * All navigation is ModalBottomSheet state hoisting — no NavController for panels (ADR-002).
 * FLAG_SECURE is applied in Phase 4 on the Preview & Crop screen only (ADR-007).
 *
 * Phase 1: Cartographic Luxe dark theme scaffold. Surface renders empty (no feature screens yet).
 * Phase 3: MapScreen() composable wired in to replace the empty Surface body.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MapaperTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // Phase 3: MapScreen() injected here
                }
            }
        }
    }
}
