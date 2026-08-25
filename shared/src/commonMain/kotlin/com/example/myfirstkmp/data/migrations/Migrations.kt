package com.example.myfirstkmp.data.migrations

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_2 = object : Migration(2, 3) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "ALTER TABLE reminders ADD COLUMN priority TEXT NOT NULL DEFAULT 'LOW'"
        )
    }
}

val MIGRATION_3 = object : Migration(3, 4) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE categories(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL)"
        )
        connection.execSQL(
            "ALTER TABLE reminders ADD COLUMN categoryId INTEGER REFERENCES categories(id) ON DELETE SET NULL"
        )
    }
}

val MIGRATION_4 = object : Migration(4, 5) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "INSERT INTO categories (name) VALUES ('WORK, UNIVERSITY, PERSONAL, SPORT')"
        )
    }
}

val MIGRATION_5 = object : Migration(5, 6) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("DELETE FROM categories WHERE name = 'WORK, UNIVERSITY, PERSONAL, SPORT'")
        connection.execSQL("INSERT INTO categories (name) VALUES ('Work')")
        connection.execSQL("INSERT INTO categories (name) VALUES ('University')")
        connection.execSQL("INSERT INTO categories (name) VALUES ('Personal')")
        connection.execSQL("INSERT INTO categories (name) VALUES ('Sport')")
    }

}