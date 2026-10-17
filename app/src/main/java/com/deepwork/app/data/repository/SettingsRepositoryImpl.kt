package com.deepwork.app.data.repository

import com.deepwork.app.data.local.prefs.SettingsDataStore
import com.deepwork.app.domain.model.Settings
import com.deepwork.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl
    @Inject
    constructor(
        private val settingsDataStore: SettingsDataStore,
    ) : SettingsRepository {
        override val settings: Flow<Settings> = settingsDataStore.settings

        override suspend fun updateSettings(settings: Settings) {
            settingsDataStore.updateSettings(settings)
        }

        override suspend fun updateAccessibilityConsent(
            grantedAtEpochMs: Long,
            disclosureVersion: Int,
        ) {
            settingsDataStore.updateAccessibilityConsent(
                grantedAtEpochMs = grantedAtEpochMs,
                disclosureVersion = disclosureVersion,
            )
        }

        override suspend fun acknowledgeOemGuidance() {
            settingsDataStore.acknowledgeOemGuidance()
        }

        override suspend fun clearSettings() {
            settingsDataStore.clearSettings()
        }
    }
