package com.deepwork.app.data.local.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object AppDatabaseMigrations {
    val migration1To2 =
        object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE session ADD COLUMN reflectionSkipCount INTEGER NOT NULL DEFAULT 0",
                )
            }
        }
}
