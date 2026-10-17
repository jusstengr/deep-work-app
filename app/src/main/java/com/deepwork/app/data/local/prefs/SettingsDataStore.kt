package com.deepwork.app.data.local.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.deepwork.app.domain.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsDataStore
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) {
        val settings: Flow<Settings> = dataStore.data.map { preferences -> preferences.toSettings() }

        suspend fun updateSettings(settings: Settings) {
            dataStore.edit { preferences ->
                preferences.write(settings)
            }
        }

        suspend fun updateAccessibilityConsent(
            grantedAtEpochMs: Long,
            disclosureVersion: Int,
        ) {
            dataStore.edit { preferences ->
                preferences[SettingsPreferenceKeys.accessibilityConsentAt] = grantedAtEpochMs
                preferences[SettingsPreferenceKeys.accessibilityDisclosureVersion] = disclosureVersion
            }
        }

        suspend fun acknowledgeOemGuidance() {
            dataStore.edit { preferences ->
                preferences[SettingsPreferenceKeys.oemGuidanceAcknowledged] = true
            }
        }

        suspend fun clearSettings() {
            dataStore.edit { preferences ->
                preferences.clear()
            }
        }
    }
