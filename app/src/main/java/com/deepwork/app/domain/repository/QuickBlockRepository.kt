package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.QuickBlock
import kotlinx.coroutines.flow.Flow

interface QuickBlockRepository {
    fun observeQuickBlock(id: String): Flow<QuickBlock?>

    fun observeUnfinalizedQuickBlocks(): Flow<List<QuickBlock>>

    suspend fun getQuickBlock(id: String): QuickBlock?

    suspend fun saveQuickBlock(quickBlock: QuickBlock)

    suspend fun finalizeQuickBlock(
        id: String,
        finalizedAtEpochMs: Long,
    )
}
