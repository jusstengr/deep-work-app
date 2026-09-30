package com.deepwork.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        SessionEntity::class,
        QuickBlockEntity::class,
        SavedBlockAppEntity::class,
        HealthEventEntity::class,
        BlockAttemptEntity::class,
        DiagnosticEventEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(RoomTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao

    abstract fun quickBlockDao(): QuickBlockDao

    abstract fun savedBlockAppDao(): SavedBlockAppDao

    abstract fun healthEventDao(): HealthEventDao

    abstract fun blockAttemptDao(): BlockAttemptDao

    abstract fun diagnosticEventDao(): DiagnosticEventDao
}
