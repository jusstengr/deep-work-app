package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.Settings
import com.deepwork.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository(
    initialSettings: Settings = Settings(),
) : SettingsRepository {
    private val settingsState = MutableStateFlow(initialSettings)

    override val settings: Flow<Settings> = settingsState

    override suspend fun updateSettings(settings: Settings) {
        settingsState.value = settings
    }

    override suspend fun updateAccessibilityConsent(
        grantedAtEpochMs: Long,
        disclosureVersion: Int,
    ) {
        settingsState.value =
            settingsState.value.copy(
                accessibilityConsentAt = grantedAtEpochMs,
                accessibilityDisclosureVersion = disclosureVersion,
            )
    }

    override suspend fun acknowledgeOemGuidance() {
        settingsState.value = settingsState.value.copy(oemGuidanceAcknowledged = true)
    }

    override suspend fun clearSettings() {
        settingsState.value = Settings()
    }

    fun settingsValue(): Settings = settingsState.value
}
