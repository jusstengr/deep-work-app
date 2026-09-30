package com.deepwork.app.platform.accessibility

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.BlockAttempt
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.BlockAttemptRepository
import com.deepwork.app.domain.repository.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockAttemptRecorder
    @Inject
    constructor(
        private val blockAttemptRepository: BlockAttemptRepository,
        private val sessionRepository: SessionRepository,
        private val accessibilityBlockAttemptPublisher: AccessibilityBlockAttemptPublisher,
        private val clock: Clock,
    ) {
        suspend fun record(
            owner: ProtectionOwner,
            packageName: String,
            redirectSucceeded: Boolean,
        ) {
            val attempt =
                BlockAttempt(
                    ownerId = owner.id,
                    ownerType = owner.type,
                    packageName = packageName,
                    timestampEpochMs = clock.currentTimeMillis(),
                    redirectSucceeded = redirectSucceeded,
                )

            blockAttemptRepository.recordAttempt(attempt)
            if (owner.type == OwnerType.SESSION) {
                sessionRepository.incrementBlockedAttemptCount(owner.id)
            }
            accessibilityBlockAttemptPublisher.publish(attempt)
        }
    }
