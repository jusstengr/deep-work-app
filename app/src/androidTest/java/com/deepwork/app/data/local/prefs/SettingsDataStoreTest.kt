package com.deepwork.app.data.local.prefs

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.deepwork.app.domain.model.Settings
import com.deepwork.app.domain.model.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.UUID

class SettingsDataStoreTest {
    private lateinit var scope: CoroutineScope
    private lateinit var settingsFile: File
    private lateinit var settingsDataStore: SettingsDataStore

    @Before
    fun createSettingsDataStore() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        settingsFile = File(context.cacheDir, "settings-${UUID.randomUUID()}.preferences_pb")
        settingsDataStore =
            SettingsDataStore(
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { settingsFile },
                ),
            )
    }

    @After
    fun closeSettingsDataStore() {
        scope.cancel()
        settingsFile.delete()
    }

    @Test
    fun settingsUseDocumentedDefaultsAndPersistEveryValue() =
        runBlocking {
            assertEquals(Settings(), settingsDataStore.settings.first())

            val expected =
                Settings(
                    userName = "Aditya",
                    themeMode = ThemeMode.SYSTEM,
                    defaultDurationMinutes = 90,
                    dailyTargetMinutes = 180,
                    notificationProtectionDefault = true,
                    quickBlockDefaultDurationMinutes = 30,
                    accessibilityConsentAt = 1_000,
                    accessibilityDisclosureVersion = 2,
                    oemGuidanceAcknowledged = true,
                    onboardingCompleted = true,
                )

            settingsDataStore.updateSettings(expected)

            assertEquals(expected, settingsDataStore.settings.first())

            settingsDataStore.clearSettings()

            assertEquals(Settings(), settingsDataStore.settings.first())
        }
}
