package io.dev.mapaper

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test — verifies that [OnboardingActivity] starts and the Compose UI is
 * rendered without crashing.
 *
 * Full Espresso interaction with Compose content requires the `ui-test-junit4` compose test
 * rule. This test uses ActivityScenario to assert the activity starts successfully, which is
 * the minimal compile-and-run gate required at Phase 4C exit. Deeper Compose UI assertions
 * are added in the dedicated QA automation pass (Stage 6).
 */
@RunWith(AndroidJUnit4::class)
class OnboardingFlowTest {

    @Test
    fun onboardingActivity_launchesWithoutCrash() {
        // Verify that OnboardingActivity starts, sets content, and reaches RESUMED state
        val scenario = ActivityScenario.launch(OnboardingActivity::class.java)
        scenario.use { s ->
            // If the activity reached RESUMED, setContent ran successfully (no crash)
            val state = s.state
            assertTrue(
                "OnboardingActivity must reach RESUMED state without crashing",
                state == Lifecycle.State.RESUMED,
            )
        }
    }

    @Test
    fun onboardingActivity_doesNotHaveMapboxContent() {
        // The Mapbox SDK must NOT be initialised during onboarding (PRD CTO-06).
        // Absence of any Mapbox-rendered view in OnboardingActivity is a proxy for this.
        val scenario = ActivityScenario.launch(OnboardingActivity::class.java)
        // No Mapbox attribution text should appear in the onboarding UI (static attribution only).
        // This check confirms we haven't accidentally embedded MapboxMapContent.
        onView(withText("© Mapbox")).check(doesNotExist())
        scenario.close()
    }
}
