package com.deepwork.app.platform.oem

import com.deepwork.app.domain.repository.OemGuidanceRepository
import com.deepwork.app.domain.repository.OemGuidanceSettingsNavigator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class OemGuidanceModule {
    @Binds
    abstract fun bindOemGuidanceRepository(implementation: OemGuidanceProvider): OemGuidanceRepository

    @Binds
    abstract fun bindOemGuidanceSettingsNavigator(
        implementation: OemGuidanceSettingsLauncher,
    ): OemGuidanceSettingsNavigator
}
