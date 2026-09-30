package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.BlockAttemptDao
import com.deepwork.app.domain.model.BlockAttempt
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.BlockAttemptRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockAttemptRepositoryImpl
    @Inject
    constructor(
        private val blockAttemptDao: BlockAttemptDao,
    ) : BlockAttemptRepository {
        override fun observeAttempts(owner: ProtectionOwner): Flow<List<BlockAttempt>> =
            blockAttemptDao.observeForOwner(owner.id, owner.type).map { attempts ->
                attempts.map { attempt -> attempt.toDomain() }
            }

        override suspend fun recordAttempt(blockAttempt: BlockAttempt): Long =
            blockAttemptDao.insert(blockAttempt.toEntity())
    }
