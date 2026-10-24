package com.deepwork.app.platform.service

import com.deepwork.app.domain.protection.IntegrityCalculator
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import com.deepwork.app.domain.session.SessionRecovery
import com.deepwork.app.domain.session.SessionStateMachine
import com.deepwork.app.platform.boot.AndroidBootIdProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ProtectionServiceModule {
    @Binds
    abstract fun bindBootIdProvider(implementation: AndroidBootIdProvider): BootIdProvider

    @Binds
    abstract fun bindProtectionServiceController(
        implementation: AndroidProtectionServiceController,
    ): ProtectionServiceController

    @Binds
    abstract fun bindSessionCompletionNotifier(
        implementation: AndroidSessionCompletionNotifier,
    ): SessionCompletionNotifier

    @Binds
    abstract fun bindSessionReflectionPromptTracker(
        implementation: InMemorySessionReflectionPromptTracker,
    ): SessionReflectionPromptTracker

    companion object {
        @Provides
        fun provideIntegrityCalculator(): IntegrityCalculator = IntegrityCalculator()

        @Provides
        fun provideSessionRecovery(): SessionRecovery = SessionRecovery()

        @Provides
        fun provideSessionStateMachine(): SessionStateMachine = SessionStateMachine()
    }
}
