package com.deepwork.app.data.repository

import com.deepwork.app.domain.repository.BlockAttemptRepository
import com.deepwork.app.domain.repository.BlocklistRepository
import com.deepwork.app.domain.repository.DiagnosticEventRepository
import com.deepwork.app.domain.repository.HealthEventRepository
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.repository.SettingsRepository
import com.deepwork.app.domain.repository.UserDataRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataRepositoryModule {
    @Binds
    abstract fun bindSessionRepository(implementation: SessionRepositoryImpl): SessionRepository

    @Binds
    abstract fun bindQuickBlockRepository(implementation: QuickBlockRepositoryImpl): QuickBlockRepository

    @Binds
    abstract fun bindBlocklistRepository(implementation: BlocklistRepositoryImpl): BlocklistRepository

    @Binds
    abstract fun bindHealthEventRepository(implementation: HealthEventRepositoryImpl): HealthEventRepository

    @Binds
    abstract fun bindBlockAttemptRepository(implementation: BlockAttemptRepositoryImpl): BlockAttemptRepository

    @Binds
    abstract fun bindDiagnosticEventRepository(
        implementation: DiagnosticEventRepositoryImpl,
    ): DiagnosticEventRepository

    @Binds
    abstract fun bindSettingsRepository(implementation: SettingsRepositoryImpl): SettingsRepository

    @Binds
    abstract fun bindUserDataRepository(implementation: UserDataRepositoryImpl): UserDataRepository
}
