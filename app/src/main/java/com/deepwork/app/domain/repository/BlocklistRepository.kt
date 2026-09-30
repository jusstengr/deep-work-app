package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.SavedBlockApp
import kotlinx.coroutines.flow.Flow

interface BlocklistRepository {
    fun observeSavedBlockApps(): Flow<List<SavedBlockApp>>

    suspend fun saveBlockApp(savedBlockApp: SavedBlockApp)

    suspend fun removeBlockApp(packageName: String)
}
