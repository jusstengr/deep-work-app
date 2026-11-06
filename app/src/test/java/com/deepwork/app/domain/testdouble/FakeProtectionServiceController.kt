package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.repository.ProtectionServiceController

class FakeProtectionServiceController : ProtectionServiceController {
    var startIfLiveProtectionExistsCallCount = 0
    var stopActiveProtectionCallCount = 0
    var reconciliationRequestCount = 0

    override suspend fun startIfLiveProtectionExists() {
        startIfLiveProtectionExistsCallCount += 1
    }

    override suspend fun stopActiveProtection() {
        stopActiveProtectionCallCount += 1
    }

    override fun requestReconciliation() {
        reconciliationRequestCount += 1
    }
}
