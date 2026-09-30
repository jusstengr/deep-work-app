package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.model.BlockAttempt
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.BlockingController
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilityBlockingController
    @Inject
    constructor(
        private val enforcementSnapshotUpdater: EnforcementSnapshotUpdater,
        private val accessibilityServiceConnectionState: AccessibilityServiceConnectionState,
        accessibilityBlockAttemptPublisher: AccessibilityBlockAttemptPublisher,
    ) : BlockingController {
        override val health: Flow<HealthSnapshot> =
            accessibilityServiceConnectionState.isConnected.map { isConnected ->
                if (isConnected) {
                    HealthSnapshot(
                        mechanism = Mechanism.APP_BLOCKING,
                        health = ProtectionHealth.ACTIVE,
                        reason = HealthReason.OK,
                    )
                } else {
                    HealthSnapshot(
                        mechanism = Mechanism.APP_BLOCKING,
                        health = ProtectionHealth.UNAVAILABLE,
                        reason = HealthReason.ACCESSIBILITY_NOT_CONNECTED,
                    )
                }
            }

        override val attempts: Flow<BlockAttempt> = accessibilityBlockAttemptPublisher.attempts

        override suspend fun startProtecting(
            owner: ProtectionOwner,
            packages: Set<String>,
            endsAtElapsedMs: Long,
        ) {
            enforcementSnapshotUpdater.start()
        }

        override suspend fun stopProtecting(owner: ProtectionOwner) {
            enforcementSnapshotUpdater.start()
        }
    }
