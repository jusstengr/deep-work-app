package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.repository.BlockingController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AccessibilityModule {
    @Binds
    abstract fun bindBlockingController(implementation: AccessibilityBlockingController): BlockingController
}
