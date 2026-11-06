package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.AppDatabase
import com.deepwork.app.domain.repository.UserDataRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserDataRepositoryImpl
    @Inject
    constructor(
        private val appDatabase: AppDatabase,
    ) : UserDataRepository {
        override suspend fun clearAllData() {
            withContext(Dispatchers.IO) {
                appDatabase.clearAllTables()
            }
        }
    }
