package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.InstalledApp

interface InstalledAppRepository {
    suspend fun getInstalledApps(): List<InstalledApp>
}
