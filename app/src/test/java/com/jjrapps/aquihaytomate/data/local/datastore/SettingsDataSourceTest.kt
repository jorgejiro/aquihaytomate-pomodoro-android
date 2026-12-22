package com.jjrapps.aquihaytomate.data.local.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jjrapps.aquihaytomate.domain.model.TickSound
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The break no longer starts by itself on a fresh install, but an install from before 1.7 that never
 * touched the switch keeps chaining into the break as it always did: a default that flips under an
 * existing user is a behaviour change nobody asked for.
 */
class SettingsDataSourceTest {

    private val dir: File = Files.createTempDirectory("settings-test").toFile()
    private val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher())
    private val dataStore = PreferenceDataStoreFactory.create(scope = scope) {
        File(dir, "settings.preferences_pb")
    }
    private val source = SettingsDataSource(dataStore)

    @After
    fun tearDown() {
        scope.cancel()
        dir.deleteRecursively()
    }

    @Test
    fun `a fresh install does not start the break by itself`() = runTest {
        assertFalse(source.current().autoStartBreak)
    }

    @Test
    fun `finishing the onboarding keeps the break off`() = runTest {
        source.setOnboardingDone(true)

        assertFalse(source.current().autoStartBreak)
    }

    @Test
    fun `an older install that never touched the switch keeps the break on`() = runTest {
        dataStore.edit { it[booleanPreferencesKey("onboarding_done")] = true }

        assertTrue(source.current().autoStartBreak)
    }

    @Test
    fun `a switch the user set is kept either way`() = runTest {
        dataStore.edit { it[booleanPreferencesKey("onboarding_done")] = true }
        source.setAutoStartBreak(false)
        assertFalse(source.current().autoStartBreak)

        source.setAutoStartBreak(true)
        assertTrue(source.current().autoStartBreak)
    }

    @Test
    fun `ticking is off until the user turns it on`() = runTest {
        assertFalse(source.current().tickEnabled)

        source.setTickEnabled(true)
        assertTrue(source.current().tickEnabled)
    }

    @Test
    fun `the chosen tick is kept and an unknown one falls back to the default`() = runTest {
        source.setTickSound(TickSound.METRONOME)
        assertEquals(TickSound.METRONOME, source.current().tickSound)

        dataStore.edit { it[stringPreferencesKey("tick_sound")] = "gone" }
        assertEquals(TickSound.DEFAULT, source.current().tickSound)
    }
}
