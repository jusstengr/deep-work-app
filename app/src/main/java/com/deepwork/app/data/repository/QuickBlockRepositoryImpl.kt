package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.QuickBlockDao
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.repository.QuickBlockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuickBlockRepositoryImpl
    @Inject
    constructor(
        private val quickBlockDao: QuickBlockDao,
    ) : QuickBlockRepository {
        override fun observeQuickBlock(id: String): Flow<QuickBlock?> =
            quickBlockDao.observeById(id).map { quickBlock -> quickBlock?.toDomain() }

        override fun observeUnfinalizedQuickBlocks(): Flow<List<QuickBlock>> =
            quickBlockDao.observeUnfinalized().map { quickBlocks ->
                quickBlocks.map { quickBlock -> quickBlock.toDomain() }
            }

        override suspend fun getQuickBlock(id: String): QuickBlock? = quickBlockDao.getById(id)?.toDomain()

        override suspend fun saveQuickBlock(quickBlock: QuickBlock) {
            quickBlockDao.upsert(quickBlock.toEntity())
        }

        override suspend fun finalizeQuickBlock(
            id: String,
            finalizedAtEpochMs: Long,
        ) {
            quickBlockDao.finalize(id, finalizedAtEpochMs)
        }
    }
