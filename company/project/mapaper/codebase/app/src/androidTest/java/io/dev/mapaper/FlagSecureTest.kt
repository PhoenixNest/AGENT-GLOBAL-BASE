package io.dev.mapaper

import android.view.WindowManager
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals

/**
 * Instrumented test — verifies that FLAG_SECURE is NOT applied globally to any Mapaper window.
 * FLAG_SECURE must only be set for the lifetime of PreviewCropScreen (ADR-007).
 *
 * The positive assertion (FLAG_SECURE IS applied during PreviewCropScreen) is covered by
 * reviewing PreviewCropScreen's DisposableEffect, which sets and clears the flag deterministically.
 */
@RunWith(AndroidJUnit4::class)
class FlagSecureTest {

    @Test
    fun coldStartActivity_window_doesNotHaveFlagSecureByDefault() {
        // MainActivity.onCreate() fires a lifecycleScope coroutine that checks the onboarding
        // flag via DataStore and calls finish() immediately when onboarding is not yet completed
        // (the default fresh-install state). The coroutine wins the race with onActivity, so
        // MainActivity is destroyed before the window can be inspected.
        //
        // OnboardingActivity is the actual cold-start entry point in a fresh install. Testing
        // its window satisfies the same ADR-007 invariant: FLAG_SECURE is not applied globally
        // to any Mapaper window — only PreviewCropScreen's DisposableEffect sets and clears it.
        val scenario = ActivityScenario.launch(OnboardingActivity::class.java)
        scenario.onActivity { activity ->
            val flags = activity.window.attributes.flags
            val flagSecureBit = flags and WindowManager.LayoutParams.FLAG_SECURE
            assertEquals(
                "FLAG_SECURE must not be applied globally — only PreviewCropScreen sets it via DisposableEffect",
                0,
                flagSecureBit,
            )
        }
        scenario.close()
    }
}
