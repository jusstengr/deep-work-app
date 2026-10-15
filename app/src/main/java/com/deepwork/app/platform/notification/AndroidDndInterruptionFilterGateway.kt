package com.deepwork.app.platform.notification

import android.app.NotificationManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidDndInterruptionFilterGateway
    @Inject
    constructor(
        private val notificationManager: NotificationManager,
    ) : DndInterruptionFilterGateway {
        override fun hasPolicyAccess(): Boolean = notificationManager.isNotificationPolicyAccessGranted

        override fun currentInterruptionFilter(): Int = notificationManager.currentInterruptionFilter

        override fun activatePriorityFilter() {
            notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        }

        override fun isPriorityFilterActive(): Boolean =
            currentInterruptionFilter() == NotificationManager.INTERRUPTION_FILTER_PRIORITY

        override fun restoreInterruptionFilter(interruptionFilter: Int) {
            notificationManager.setInterruptionFilter(interruptionFilter)
        }
    }
