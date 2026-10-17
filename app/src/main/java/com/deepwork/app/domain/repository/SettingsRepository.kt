package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.Settings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<Settings>

    suspend fun updateSettings(settings: Settings)

    suspend fun updateAccessibilityConsent(
        grantedAtEpochMs: Long,
        disclosureVersion: Int,
    )

    suspend fun acknowledgeOemGuidance()

    suspend fun clearSettings()
}
