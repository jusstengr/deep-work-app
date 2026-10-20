package com.deepwork.app.data.local.db

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppDatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase =
        Room
            .databaseBuilder(context, AppDatabase::class.java, "deep_work.db")
            .addMigrations(AppDatabaseMigrations.migration1To2)
            .build()

    @Provides
    fun provideSessionDao(database: AppDatabase): SessionDao = database.sessionDao()

    @Provides
    fun provideQuickBlockDao(database: AppDatabase): QuickBlockDao = database.quickBlockDao()

    @Provides
    fun provideSavedBlockAppDao(database: AppDatabase): SavedBlockAppDao = database.savedBlockAppDao()

    @Provides
    fun provideHealthEventDao(database: AppDatabase): HealthEventDao = database.healthEventDao()

    @Provides
    fun provideBlockAttemptDao(database: AppDatabase): BlockAttemptDao = database.blockAttemptDao()

    @Provides
    fun provideDiagnosticEventDao(database: AppDatabase): DiagnosticEventDao = database.diagnosticEventDao()
}
