package com.deepwork.app.platform.apps

import com.deepwork.app.domain.repository.InstalledAppRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PlatformAppsModule {
    @Binds
    abstract fun bindInstalledAppRepository(implementation: InstalledAppsProvider): InstalledAppRepository
}
