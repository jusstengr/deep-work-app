package com.deepwork.app.platform.service

import android.content.Context
import android.content.Intent
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.domain.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidProtectionServiceController
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val sessionRepository: SessionRepository,
        private val quickBlockRepository: QuickBlockRepository,
        private val completionAlarmScheduler: CompletionAlarmScheduler,
    ) : ProtectionServiceController {
        override suspend fun startIfLiveProtectionExists() {
            val session = sessionRepository.observeLiveSession().first()
            val quickBlocks = quickBlockRepository.observeUnfinalizedQuickBlocks().first()
            if (session != null || quickBlocks.isNotEmpty()) {
                completionAlarmScheduler.scheduleNextCompletion()
                requestReconciliation()
            }
        }

        override suspend fun stopActiveProtection() {
            completionAlarmScheduler.cancelScheduledCompletion()
            context.stopService(Intent(context, ProtectionForegroundService::class.java))
        }

        override fun requestReconciliation() {
            ProtectionForegroundService.requestReconciliation(context)
        }
    }
