package com.deepwork.app.domain.repository

interface UserDataRepository {
    suspend fun clearAllData()
}
