package com.deepwork.app.platform.notification

interface DndInterruptionFilterGateway {
    fun hasPolicyAccess(): Boolean

    fun currentInterruptionFilter(): Int

    fun activatePriorityFilter()

    fun isPriorityFilterActive(): Boolean

    fun restoreInterruptionFilter(interruptionFilter: Int)
}
