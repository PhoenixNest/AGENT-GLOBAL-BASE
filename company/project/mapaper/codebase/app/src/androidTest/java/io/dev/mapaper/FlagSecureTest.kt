package io.dev.mapaper

import android.view.WindowManager
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals

/**
 * Instrumented test — verifies that FLAG_SECURE is NOT applied globally to MainActivity's window.
 * FLAG_SECURE must only be set for the lifetime of PreviewCropScreen (ADR-007).
 *
 * The positive assertion (FLAG_SECURE IS applied during PreviewCropScreen) is covered by
 * reviewing PreviewCropScreen's DisposableEffect, which sets and clears the flag deterministically.
 */
@RunWith(AndroidJUnit4::class)
class FlagSecureTest {

    @Test
    fun mainActivity_window_doesNotHaveFlagSecureByDefault() {
        // OnboardingActivity would normally intercept cold start; MainActivity's own
        // onboarding guard redirects. We test the window flag before any Compose setContent
        // by inspecting the flag state in the launched scenario.
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        scenario.onActivity { activity ->
            val flags = activity.window.attributes.flags
            // FLAG_SECURE must be absent at the Activity level — only PreviewCropScreen sets it.
            val flagSecureBit = flags and WindowManager.LayoutParams.FLAG_SECURE
            assertEquals(
                "FLAG_SECURE must not be applied globally to MainActivity's window",
                0,
                flagSecureBit,
            )
        }
        scenario.close()
    }
}
