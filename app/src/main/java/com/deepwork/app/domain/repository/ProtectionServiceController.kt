package com.deepwork.app.domain.repository

interface ProtectionServiceController {
    suspend fun startIfLiveProtectionExists()

    suspend fun stopActiveProtection()

    fun requestReconciliation()
}
