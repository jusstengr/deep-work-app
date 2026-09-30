package com.deepwork.app.platform.accessibility

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.HealthEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilityHealthReporter
    @Inject
    constructor(
        private val healthEventRepository: HealthEventRepository,
        private val clock: Clock,
    ) {
        private val reporterScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val stateMutex = Mutex()
        private val lastConnectionStateByOwner = mutableMapOf<ProtectionOwner, Boolean>()

        fun report(
            snapshot: EnforcementSnapshot,
            isConnected: Boolean,
        ) {
            reporterScope.launch {
                stateMutex.withLock {
                    val owners = snapshot.ownersByPackage.values.toSet()
                    lastConnectionStateByOwner.keys.retainAll(owners)

                    owners.forEach { owner ->
                        if (lastConnectionStateByOwner[owner] == isConnected) {
                            return@forEach
                        }

                        healthEventRepository.recordEvent(
                            HealthEvent(
                                ownerId = owner.id,
                                ownerType = owner.type,
                                mechanism = Mechanism.APP_BLOCKING,
                                health =
                                    if (isConnected) {
                                        ProtectionHealth.ACTIVE
                                    } else {
                                        ProtectionHealth.UNAVAILABLE
                                    },
                                reason =
                                    if (isConnected) {
                                        HealthReason.OK
                                    } else {
                                        HealthReason.ACCESSIBILITY_NOT_CONNECTED
                                    },
                                timestampEpochMs = clock.currentTimeMillis(),
                                elapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                            ),
                        )
                        lastConnectionStateByOwner[owner] = isConnected
                    }
                }
            }
        }
    }
