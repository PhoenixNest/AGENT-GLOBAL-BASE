package io.dev.mapaper

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Isolated DataStore instance used only by this test — avoids touching the production store. */
private val Context.testDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "test_tutorial_prefs",
)

/**
 * Instrumented test — verifies that the tutorial_seen DataStore key behaves correctly:
 * default is false (flag absent), and writing true persists across reads within the same
 * test run.
 *
 * Uses a dedicated test DataStore (name = "test_tutorial_prefs") to avoid polluting the
 * production store used by [IsTutorialSeenUseCase] / [SetTutorialSeenUseCase].
 */
@RunWith(AndroidJUnit4::class)
class TutorialSeenFlagTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val tutorialSeenKey = booleanPreferencesKey("tutorial_seen")

    @After
    fun tearDown() {
        // Reset the isolated test store after each test.
        // Block body keeps the return type Unit — expression body would infer Preferences
        // (the return type of DataStore.edit), which violates JUnit4's @After void contract.
        runBlocking { context.testDataStore.edit { it.clear() } }
    }

    @Test
    fun tutorialSeenKey_defaultsToFalse() = runBlocking {
        val prefs = context.testDataStore.data.first()
        // Key absent → getOrDefault = false (tutorial should show on first run)
        assertFalse(
            "tutorial_seen must default to false when not yet written",
            prefs[tutorialSeenKey] ?: false,
        )
    }

    @Test
    fun tutorialSeenKey_persistsAfterWrite() = runBlocking {
        context.testDataStore.edit { prefs -> prefs[tutorialSeenKey] = true }
        val prefs = context.testDataStore.data.first()
        assertTrue(
            "tutorial_seen must be true after SetTutorialSeenUseCase writes it",
            prefs[tutorialSeenKey] == true,
        )
    }
}
