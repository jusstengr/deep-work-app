package com.deepwork.app.platform.notification

import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.platform.diagnostics.DiagnosticLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DndNotificationController
    @Inject
    constructor(
        private val dndInterruptionFilterGateway: DndInterruptionFilterGateway,
        private val sessionRepository: SessionRepository,
        private val diagnosticLogger: DiagnosticLogger,
    ) : NotificationController {
        private val controllerMutex = Mutex()
        private val healthState = MutableStateFlow(unavailableHealth())

        override val health: Flow<HealthSnapshot> = healthState.asStateFlow()

        override suspend fun enable(owner: ProtectionOwner) {
            if (owner.type != OwnerType.SESSION) {
                return
            }

            controllerMutex.withLock {
                if (!dndInterruptionFilterGateway.hasPolicyAccess()) {
                    healthState.value = unavailableHealth()
                    return
                }

                val session = sessionRepository.getSession(owner.id)
                if (session == null || !session.notificationProtectionEnabled) {
                    healthState.value = unavailableHealth()
                    return
                }

                val priorInterruptionFilter =
                    runCatching(dndInterruptionFilterGateway::currentInterruptionFilter)
                        .getOrElse {
                            healthState.value = unavailableHealth()
                            return
                        }

                // Persist the prior filter before changing a device-wide DND setting.
                sessionRepository.saveSession(
                    session.copy(priorInterruptionFilter = priorInterruptionFilter),
                )

                val priorityFilterApplied =
                    runCatching {
                        dndInterruptionFilterGateway.activatePriorityFilter()
                        dndInterruptionFilterGateway.isPriorityFilterActive()
                    }.getOrDefault(false)

                healthState.value =
                    if (priorityFilterApplied) {
                        activeHealth()
                    } else {
                        unavailableHealth()
                    }
            }
        }

        override suspend fun recheck(owner: ProtectionOwner) {
            if (owner.type != OwnerType.SESSION) {
                return
            }

            controllerMutex.withLock {
                if (!dndInterruptionFilterGateway.hasPolicyAccess()) {
                    healthState.value = unavailableHealth()
                    return
                }

                val session = sessionRepository.getSession(owner.id)
                if (
                    session == null ||
                    !session.notificationProtectionEnabled ||
                    session.priorInterruptionFilter == null
                ) {
                    healthState.value = unavailableHealth()
                    return
                }

                healthState.value =
                    if (dndInterruptionFilterGateway.isPriorityFilterActive()) {
                        activeHealth()
                    } else {
                        HealthSnapshot(
                            mechanism = Mechanism.NOTIFICATION,
                            health = ProtectionHealth.DEGRADED,
                            reason = HealthReason.DND_FILTER_CHANGED_BY_USER,
                        )
                    }
            }
        }

        override suspend fun restore(owner: ProtectionOwner) {
            if (owner.type != OwnerType.SESSION) {
                return
            }

            controllerMutex.withLock {
                if (!dndInterruptionFilterGateway.hasPolicyAccess()) {
                    healthState.value = unavailableHealth()
                    return
                }

                val session = sessionRepository.getSession(owner.id) ?: return
                val priorInterruptionFilter = session.priorInterruptionFilter ?: return

                if (!dndInterruptionFilterGateway.isPriorityFilterActive()) {
                    diagnosticLogger.log(EVENT_DND_FILTER_CHANGED_BY_USER)
                    sessionRepository.saveSession(session.copy(priorInterruptionFilter = null))
                    healthState.value =
                        HealthSnapshot(
                            mechanism = Mechanism.NOTIFICATION,
                            health = ProtectionHealth.DEGRADED,
                            reason = HealthReason.DND_FILTER_CHANGED_BY_USER,
                        )
                    return
                }

                val restored =
                    runCatching {
                        dndInterruptionFilterGateway.restoreInterruptionFilter(priorInterruptionFilter)
                        dndInterruptionFilterGateway.currentInterruptionFilter() == priorInterruptionFilter
                    }.getOrDefault(false)

                if (restored) {
                    sessionRepository.saveSession(session.copy(priorInterruptionFilter = null))
                }
                healthState.value = unavailableHealth()
            }
        }

        private fun activeHealth() =
            HealthSnapshot(
                mechanism = Mechanism.NOTIFICATION,
                health = ProtectionHealth.ACTIVE,
                reason = HealthReason.OK,
            )

        private fun unavailableHealth() =
            HealthSnapshot(
                mechanism = Mechanism.NOTIFICATION,
                health = ProtectionHealth.UNAVAILABLE,
                reason = HealthReason.DND_ACCESS_MISSING,
            )

        private companion object {
            const val EVENT_DND_FILTER_CHANGED_BY_USER = "DND_FILTER_CHANGED_BY_USER"
        }
    }
