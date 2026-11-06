package com.deepwork.app.platform.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.domain.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompletionAlarmScheduler
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val clock: Clock,
        private val completionAlarmDeadlineCalculator: CompletionAlarmDeadlineCalculator,
        private val quickBlockRepository: QuickBlockRepository,
        private val sessionRepository: SessionRepository,
    ) {
        suspend fun scheduleNextCompletion() {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            val deadlineEpochMs =
                completionAlarmDeadlineCalculator.findNextDeadlineEpochMs(
                    liveSession = sessionRepository.observeLiveSession().first(),
                    liveQuickBlocks = quickBlockRepository.observeUnfinalizedQuickBlocks().first(),
                    nowEpochMs = clock.currentTimeMillis(),
                )
            if (deadlineEpochMs == null) {
                alarmManager.cancel(completionPendingIntent())
                return
            }

            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                deadlineEpochMs,
                completionPendingIntent(),
            )
        }

        fun cancelScheduledCompletion() {
            context
                .getSystemService(AlarmManager::class.java)
                .cancel(completionPendingIntent())
        }

        private fun completionPendingIntent(): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                COMPLETION_ALARM_REQUEST_CODE,
                Intent(context, CompletionAlarmReceiver::class.java).setAction(ACTION_RECONCILE_COMPLETION),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        private companion object {
            const val ACTION_RECONCILE_COMPLETION =
                "com.deepwork.app.action.RECONCILE_COMPLETION"
            const val COMPLETION_ALARM_REQUEST_CODE = 2_002
        }
    }
