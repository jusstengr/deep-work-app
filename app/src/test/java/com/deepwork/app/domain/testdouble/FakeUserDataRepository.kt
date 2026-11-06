package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.repository.UserDataRepository

class FakeUserDataRepository : UserDataRepository {
    var clearAllDataCallCount = 0

    override suspend fun clearAllData() {
        clearAllDataCallCount += 1
    }
}
