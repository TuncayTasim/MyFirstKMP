package com.example.myfirstkmp

import android.content.Context
import androidx.room.RoomDatabase
import androidx.room.Room
import com.example.myfirstkmp.data.migrations.MIGRATION_2
import com.example.myfirstkmp.data.ReminderDatabase
import com.example.myfirstkmp.data.migrations.MIGRATION_3
import com.example.myfirstkmp.data.migrations.MIGRATION_4
import com.example.myfirstkmp.data.migrations.MIGRATION_5

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<ReminderDatabase> {
    val appContext = context.applicationContext
    val dbPath = appContext.getDatabasePath("reminder_database.db")
    return Room.databaseBuilder(
        appContext,
        ReminderDatabase::class.java,
        dbPath.path
    )
        .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
        .addMigrations(MIGRATION_2, MIGRATION_3, MIGRATION_4, MIGRATION_5)
}