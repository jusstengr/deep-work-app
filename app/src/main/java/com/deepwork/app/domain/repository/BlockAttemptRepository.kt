package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.BlockAttempt
import com.deepwork.app.domain.model.ProtectionOwner
import kotlinx.coroutines.flow.Flow

interface BlockAttemptRepository {
    fun observeAttempts(owner: ProtectionOwner): Flow<List<BlockAttempt>>

    suspend fun recordAttempt(blockAttempt: BlockAttempt): Long
}
