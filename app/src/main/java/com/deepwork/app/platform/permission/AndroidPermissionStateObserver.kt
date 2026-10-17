package com.deepwork.app.platform.permission

import com.deepwork.app.domain.model.AccessibilityProtectionState
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.protection.AccessibilityHealthEvaluator
import com.deepwork.app.domain.repository.ConsentRepository
import com.deepwork.app.domain.repository.PermissionChecker
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.platform.accessibility.AccessibilityServiceConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidPermissionStateObserver
    @Inject
    constructor(
        private val consentRepository: ConsentRepository,
        private val permissionChecker: PermissionChecker,
        private val accessibilityServiceConnectionState: AccessibilityServiceConnectionState,
        private val advancedProtectionDetector: AdvancedProtectionDetector,
    ) : PermissionStateObserver {
        private val accessibilityHealthEvaluator = AccessibilityHealthEvaluator()
        private val healthState =
            MutableStateFlow(
                HealthSnapshot(
                    mechanism = Mechanism.APP_BLOCKING,
                    health = ProtectionHealth.UNAVAILABLE,
                    reason = HealthReason.CONSENT_MISSING,
                ),
            )
        private var monitoringJob: Job? = null

        override val appBlockingHealth: StateFlow<HealthSnapshot> = healthState.asStateFlow()

        override suspend fun refresh() {
            updateHealth(consentRepository.accessibilityConsent.first().isCurrentDisclosureAccepted)
        }

        override fun startMonitoring(scope: CoroutineScope) {
            monitoringJob?.cancel()
            monitoringJob =
                scope.launch {
                    combine(
                        consentRepository.accessibilityConsent,
                        accessibilityServiceConnectionState.isConnected,
                        advancedProtectionDetector.isEnabled,
                    ) { consent, _, _ -> consent.isCurrentDisclosureAccepted }
                        .collect(::updateHealth)
                }
        }

        override fun stopMonitoring() {
            monitoringJob?.cancel()
            monitoringJob = null
        }

        private fun updateHealth(consentAccepted: Boolean) {
            healthState.value =
                accessibilityHealthEvaluator.evaluate(
                    AccessibilityProtectionState(
                        consentAccepted = consentAccepted,
                        accessibilityEnabledInSettings =
                            permissionChecker.accessibilityEnabledInSettings(),
                        accessibilityConnected = permissionChecker.accessibilityConnected(),
                        postNotificationsGranted = permissionChecker.postNotificationsGranted(),
                        advancedProtectionEnabled = permissionChecker.advancedProtectionEnabled(),
                    ),
                )
        }
    }
