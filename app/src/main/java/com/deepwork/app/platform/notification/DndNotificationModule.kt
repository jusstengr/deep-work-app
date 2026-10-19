package com.deepwork.app.platform.notification

import android.app.NotificationManager
import android.content.Context
import com.deepwork.app.domain.repository.DndPolicyAccessNavigator
import com.deepwork.app.domain.repository.NotificationController
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DndNotificationModule {
    @Binds
    abstract fun bindDndInterruptionFilterGateway(
        implementation: AndroidDndInterruptionFilterGateway,
    ): DndInterruptionFilterGateway

    @Binds
    abstract fun bindNotificationController(implementation: DndNotificationController): NotificationController

    @Binds
    abstract fun bindDndPolicyAccessNavigator(implementation: DndPolicyAccessLauncher): DndPolicyAccessNavigator

    companion object {
        @Provides
        fun provideNotificationManager(
            @ApplicationContext context: Context,
        ): NotificationManager = context.getSystemService(NotificationManager::class.java)
    }
}
