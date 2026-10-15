package com.deepwork.app.platform.notification.debug

import android.app.NotificationManager
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.DiagnosticEvent
import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.repository.DiagnosticEventRepository
import com.deepwork.app.domain.repository.HealthEventRepository
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.platform.notification.DndInterruptionFilterGateway
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class M4VerificationController
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
        private val healthEventRepository: HealthEventRepository,
        private val diagnosticEventRepository: DiagnosticEventRepository,
        private val notificationController: NotificationController,
        private val dndInterruptionFilterGateway: DndInterruptionFilterGateway,
        private val clock: Clock,
    ) {
        private val refreshes = MutableStateFlow(0)
        private val verificationHealth = MutableStateFlow(unavailableHealth())

        val report: Flow<M4VerificationReport> =
            combine(
                sessionRepository.observeSession(OWNER.id),
                verificationHealth,
                diagnosticEventRepository.observeEvents(),
                refreshes,
            ) { session, healthSnapshot, diagnosticEvents, _ ->
                M4VerificationReport(
                    policyAccessGranted = dndInterruptionFilterGateway.hasPolicyAccess(),
                    currentInterruptionFilter =
                        dndInterruptionFilterGateway.currentInterruptionFilter().toDisplayName(),
                    storedPriorInterruptionFilter =
                        session?.priorInterruptionFilter?.toDisplayName(),
                    healthSnapshot = healthSnapshot,
                    userChangeLogCount = diagnosticEvents.count { event -> event.isDndUserChange() },
                )
            }

        suspend fun start(): String {
            if (!dndInterruptionFilterGateway.hasPolicyAccess()) {
                refresh()
                return "Grant Do Not Disturb access first."
            }

            val startedAtEpochMs = clock.currentTimeMillis()
            val startedAtElapsedRealtimeMs = clock.elapsedRealtimeMillis()
            sessionRepository.saveSession(
                Session(
                    id = OWNER.id,
                    createdAt = startedAtEpochMs,
                    startedAtEpochMs = startedAtEpochMs,
                    startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
                    bootId = null,
                    zoneId = clock.zoneId().id,
                    plannedDurationMs = VERIFICATION_DURATION_MS,
                    endedAtEpochMs = null,
                    actualDurationMs = null,
                    status = SessionStatus.ACTIVE,
                    goal = "M4 DND verification",
                    goalOutcome = null,
                    distractionBucket = null,
                    distractionCategories = emptyList(),
                    quitReason = null,
                    blockedApps = emptyList(),
                    notificationProtectionEnabled = true,
                    priorInterruptionFilter = null,
                    blockedAttemptCount = 0,
                    integrityState = IntegrityState.PROTECTION_UNAVAILABLE,
                    protectedDurationMs = 0,
                    clockAnomaly = false,
                ),
            )
            notificationController.enable(OWNER)
            val healthSnapshot = notificationController.health.first()
            verificationHealth.value = healthSnapshot
            recordHealth(healthSnapshot)
            refresh()
            return "Priority DND verification started."
        }

        suspend fun restore(): String {
            notificationController.restore(OWNER)
            val healthSnapshot = notificationController.health.first()
            verificationHealth.value = healthSnapshot
            if (healthSnapshot.health == ProtectionHealth.DEGRADED) {
                recordHealth(healthSnapshot)
            }

            sessionRepository.getSession(OWNER.id)?.let { session ->
                sessionRepository.saveSession(
                    session.copy(
                        endedAtEpochMs = clock.currentTimeMillis(),
                        actualDurationMs =
                            (clock.elapsedRealtimeMillis() - session.startedAtElapsedRealtimeMs)
                                .coerceAtLeast(0),
                        status = SessionStatus.QUIT,
                    ),
                )
            }
            refresh()
            return "DND restore requested."
        }

        fun refresh() {
            refreshes.update { value -> value + 1 }
        }

        private suspend fun recordHealth(healthSnapshot: HealthSnapshot) {
            healthEventRepository.recordEvent(
                HealthEvent(
                    ownerId = OWNER.id,
                    ownerType = OWNER.type,
                    mechanism = Mechanism.NOTIFICATION,
                    health = healthSnapshot.health,
                    reason = healthSnapshot.reason,
                    timestampEpochMs = clock.currentTimeMillis(),
                    elapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                ),
            )
        }

        private fun Int.toDisplayName(): String =
            when (this) {
                NotificationManager.INTERRUPTION_FILTER_ALL -> "All"
                NotificationManager.INTERRUPTION_FILTER_PRIORITY -> "Priority"
                NotificationManager.INTERRUPTION_FILTER_ALARMS -> "Alarms"
                NotificationManager.INTERRUPTION_FILTER_NONE -> "None"
                else -> "Unknown"
            }

        private fun DiagnosticEvent.isDndUserChange(): Boolean = eventType == EVENT_DND_FILTER_CHANGED_BY_USER

        private fun unavailableHealth() =
            HealthSnapshot(
                mechanism = Mechanism.NOTIFICATION,
                health = ProtectionHealth.UNAVAILABLE,
                reason = HealthReason.DND_ACCESS_MISSING,
            )

        private companion object {
            val OWNER = ProtectionOwner(id = "m4-verification", type = OwnerType.SESSION)
            const val VERIFICATION_DURATION_MS = 15 * 60 * 1_000L
            const val EVENT_DND_FILTER_CHANGED_BY_USER = "DND_FILTER_CHANGED_BY_USER"
        }
    }
