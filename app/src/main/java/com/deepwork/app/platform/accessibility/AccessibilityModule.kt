package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.InterruptionNavigator
import com.deepwork.app.domain.repository.InterruptionPresentationReporter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AccessibilityModule {
    @Binds
    abstract fun bindBlockingController(implementation: AccessibilityBlockingController): BlockingController

    @Binds
    abstract fun bindInterruptionNavigator(implementation: AndroidInterruptionNavigator): InterruptionNavigator

    @Binds
    abstract fun bindInterruptionPresentationReporter(
        implementation: InterruptionPresentationTracker,
    ): InterruptionPresentationReporter
}
