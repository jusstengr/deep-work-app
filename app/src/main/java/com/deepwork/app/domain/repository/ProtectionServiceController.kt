package com.deepwork.app.domain.repository

interface ProtectionServiceController {
    suspend fun startIfLiveProtectionExists()

    fun requestReconciliation()
}
