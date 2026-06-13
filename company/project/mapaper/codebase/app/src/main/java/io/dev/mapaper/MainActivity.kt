package io.dev.mapaper

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.dev.mapaper.domain.usecase.settings.IsOnboardingCompletedUseCase
import io.dev.mapaper.presentation.theme.MapaperTheme
import io.dev.mapaper.presentation.ui.screen.MapScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Single Activity — the sole exported Android component.
 *
 * On cold start, reads [IsOnboardingCompletedUseCase] from DataStore. If the flag is false the
 * user has never finished onboarding: MainActivity redirects to [OnboardingActivity] and finishes
 * itself so the back button does not return here during onboarding.
 *
 * When onboarding launches this activity after the user picks a landmark, it passes
 * [EXTRA_INITIAL_LANDMARK] so the map camera can fly to that landmark immediately.
 *
 * FLAG_SECURE is applied on the Preview & Crop screen only.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        // Fully transparent system bars (no auto contrast scrim) so app-drawn scrims — the
        // tutorial dim, side-panel scrim, and save overlay — extend edge-to-edge under the
        // status bar and navigation bar instead of leaving a lighter system band there.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        // Disable the system's auto navigation-bar contrast scrim (API 29+) for the same reason.
        window.isNavigationBarContrastEnforced = false

        val initialLandmarkId = intent.getStringExtra(EXTRA_INITIAL_LANDMARK)

        // Read the onboarding flag asynchronously. The DataStore file is opened on first access
        // so the first() emission arrives within < 2 ms on warm storage (L3 harness boundary).
        lifecycleScope.launch {
            val isCompleted = isOnboardingCompletedUseCase().first()
            if (!isCompleted) {
                startActivity(Intent(this@MainActivity, OnboardingActivity::class.java))
                finish()
            } else {
                setContent {
                    MapaperTheme {
                        MapScreen(initialLandmarkId = initialLandmarkId)
                    }
                }
            }
        }
    }

    companion object {
        /** Intent extra key for the landmark id chosen on [OnboardingActivity] Screen 3. */
        const val EXTRA_INITIAL_LANDMARK = "extra_initial_landmark"
    }
}
