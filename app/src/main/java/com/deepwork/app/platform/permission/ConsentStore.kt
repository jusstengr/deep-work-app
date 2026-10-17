package com.deepwork.app.platform.permission

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.AccessibilityConsent
import com.deepwork.app.domain.repository.ConsentRepository
import com.deepwork.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConsentStore
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val clock: Clock,
    ) : ConsentRepository {
        override val accessibilityConsent: Flow<AccessibilityConsent> =
            settingsRepository.settings.map { settings ->
                AccessibilityConsent(
                    grantedAtEpochMs = settings.accessibilityConsentAt,
                    isCurrentDisclosureAccepted =
                        settings.accessibilityConsentAt != null &&
                            settings.accessibilityDisclosureVersion == DISCLOSURE_VERSION,
                )
            }

        override suspend fun recordAccessibilityConsent() {
            settingsRepository.updateAccessibilityConsent(
                grantedAtEpochMs = clock.currentTimeMillis(),
                disclosureVersion = DISCLOSURE_VERSION,
            )
        }

        companion object {
            const val DISCLOSURE_VERSION = 1
        }
    }
