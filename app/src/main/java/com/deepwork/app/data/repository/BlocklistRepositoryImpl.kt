package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.SavedBlockAppDao
import com.deepwork.app.domain.model.SavedBlockApp
import com.deepwork.app.domain.repository.BlocklistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlocklistRepositoryImpl
    @Inject
    constructor(
        private val savedBlockAppDao: SavedBlockAppDao,
    ) : BlocklistRepository {
        override fun observeSavedBlockApps(): Flow<List<SavedBlockApp>> =
            savedBlockAppDao.observeAll().map { savedApps ->
                savedApps.map { savedApp -> savedApp.toDomain() }
            }

        override suspend fun saveBlockApp(savedBlockApp: SavedBlockApp) {
            savedBlockAppDao.upsert(savedBlockApp.toEntity())
        }

        override suspend fun removeBlockApp(packageName: String) {
            savedBlockAppDao.delete(packageName)
        }
    }
