package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.repository.SettingsRepository
import com.deepwork.app.domain.repository.UserDataRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class DeleteAllUserDataUseCase
    @Inject
    constructor(
        private val blockingController: BlockingController,
        private val notificationController: NotificationController,
        private val protectionServiceController: ProtectionServiceController,
        private val quickBlockRepository: QuickBlockRepository,
        private val sessionReflectionPromptTracker: SessionReflectionPromptTracker,
        private val sessionRepository: SessionRepository,
        private val settingsRepository: SettingsRepository,
        private val userDataRepository: UserDataRepository,
    ) {
        suspend operator fun invoke() {
            val liveSession = sessionRepository.observeLiveSession().first()
            val liveQuickBlocks = quickBlockRepository.observeUnfinalizedQuickBlocks().first()

            liveSession?.let { session ->
                val owner = ProtectionOwner(session.id, OwnerType.SESSION)
                if (session.blockedApps.isNotEmpty()) {
                    blockingController.stopProtecting(owner)
                }
                if (session.notificationProtectionEnabled) {
                    notificationController.restore(owner)
                }
            }
            liveQuickBlocks.forEach { quickBlock ->
                blockingController.stopProtecting(
                    ProtectionOwner(quickBlock.id, OwnerType.QUICK_BLOCK),
                )
            }

            sessionReflectionPromptTracker.clear()
            protectionServiceController.stopActiveProtection()
            userDataRepository.clearAllData()
            settingsRepository.clearSettings()
        }
    }
