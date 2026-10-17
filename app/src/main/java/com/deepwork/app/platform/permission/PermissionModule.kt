package com.deepwork.app.platform.permission

import com.deepwork.app.domain.repository.AccessibilitySettingsNavigator
import com.deepwork.app.domain.repository.ConsentRepository
import com.deepwork.app.domain.repository.PermissionChecker
import com.deepwork.app.domain.repository.PermissionStateObserver
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PermissionModule {
    @Binds
    abstract fun bindConsentRepository(implementation: ConsentStore): ConsentRepository

    @Binds
    abstract fun bindAccessibilitySettingsNavigator(
        implementation: AccessibilitySettingsLauncher,
    ): AccessibilitySettingsNavigator

    @Binds
    abstract fun bindPermissionChecker(implementation: AndroidPermissionChecker): PermissionChecker

    @Binds
    abstract fun bindPermissionStateObserver(implementation: AndroidPermissionStateObserver): PermissionStateObserver
}
