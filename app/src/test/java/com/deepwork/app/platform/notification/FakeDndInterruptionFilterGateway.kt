package com.deepwork.app.platform.notification

import android.app.NotificationManager

class FakeDndInterruptionFilterGateway : DndInterruptionFilterGateway {
    var policyAccessGranted = true
    var interruptionFilter = NotificationManager.INTERRUPTION_FILTER_ALL
    var priorityActivationCount = 0
    val restoredFilters = mutableListOf<Int>()

    override fun hasPolicyAccess(): Boolean = policyAccessGranted

    override fun currentInterruptionFilter(): Int = interruptionFilter

    override fun activatePriorityFilter() {
        priorityActivationCount += 1
        interruptionFilter = NotificationManager.INTERRUPTION_FILTER_PRIORITY
    }

    override fun isPriorityFilterActive(): Boolean =
        interruptionFilter == NotificationManager.INTERRUPTION_FILTER_PRIORITY

    override fun restoreInterruptionFilter(interruptionFilter: Int) {
        restoredFilters += interruptionFilter
        this.interruptionFilter = interruptionFilter
    }
}
