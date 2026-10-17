package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.model.BlockAttempt
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.PermissionStateObserver
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilityBlockingController
    @Inject
    constructor(
        private val enforcementSnapshotUpdater: EnforcementSnapshotUpdater,
        permissionStateObserver: PermissionStateObserver,
        accessibilityBlockAttemptPublisher: AccessibilityBlockAttemptPublisher,
    ) : BlockingController {
        override val health: Flow<HealthSnapshot> = permissionStateObserver.appBlockingHealth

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
