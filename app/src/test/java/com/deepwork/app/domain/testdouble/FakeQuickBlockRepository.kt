package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.repository.QuickBlockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeQuickBlockRepository : QuickBlockRepository {
    private val quickBlocks = MutableStateFlow<Map<String, QuickBlock>>(emptyMap())

    override fun observeQuickBlock(id: String): Flow<QuickBlock?> = quickBlocks.map { values -> values[id] }

    override fun observeUnfinalizedQuickBlocks(): Flow<List<QuickBlock>> =
        quickBlocks.map { values ->
            values.values
                .filter { quickBlock -> quickBlock.finalizedAtEpochMs == null }
                .sortedByDescending(QuickBlock::startedAtEpochMs)
        }

    override suspend fun getQuickBlock(id: String): QuickBlock? = quickBlocks.value[id]

    fun storedQuickBlock(id: String): QuickBlock? = quickBlocks.value[id]

    override suspend fun saveQuickBlock(quickBlock: QuickBlock) {
        quickBlocks.value = quickBlocks.value + (quickBlock.id to quickBlock)
    }

    override suspend fun finalizeQuickBlock(
        id: String,
        finalizedAtEpochMs: Long,
    ) {
        quickBlocks.value[id]?.let { quickBlock ->
            saveQuickBlock(quickBlock.copy(finalizedAtEpochMs = finalizedAtEpochMs))
        }
    }
}
