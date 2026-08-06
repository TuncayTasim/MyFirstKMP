package com.example.myfirstkmp.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_2= object : Migration(2, 3) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "ALTER TABLE reminders ADD COLUMN priority TEXT NOT NULL DEFAULT 'LOW'"
        )
    }
}