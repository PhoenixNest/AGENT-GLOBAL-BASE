package io.dev.mapaper

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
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
 * Single Activity — the sole exported Android component (ADR-002, ADR-007, SR-013).
 *
 * On cold start, reads [IsOnboardingCompletedUseCase] from DataStore. If the flag is false the
 * user has never finished onboarding: MainActivity redirects to [OnboardingActivity] and finishes
 * itself so the back button does not return here during onboarding.
 *
 * When onboarding launches this activity after the user picks a landmark, it passes
 * [EXTRA_INITIAL_LANDMARK] so the map camera can fly to that landmark immediately.
 *
 * FLAG_SECURE is applied in Phase 4 on the Preview & Crop screen only (ADR-007).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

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
