package com.deepwork.app.platform.service

import android.content.Context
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
    ) : ProtectionServiceController {
        override suspend fun startIfLiveProtectionExists() {
            val session = sessionRepository.observeLiveSession().first()
            val quickBlocks = quickBlockRepository.observeUnfinalizedQuickBlocks().first()
            val sessionNeedsProtection =
                session?.let { value ->
                    value.blockedApps.isNotEmpty() || value.notificationProtectionEnabled
                } == true
            if (sessionNeedsProtection || quickBlocks.isNotEmpty()) {
                requestReconciliation()
            }
        }

        override fun requestReconciliation() {
            ProtectionForegroundService.requestReconciliation(context)
        }
    }
