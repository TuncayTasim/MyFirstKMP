package com.example.myfirstkmp

import android.content.Context
import androidx.room.RoomDatabase
import androidx.room.Room
import com.example.myfirstkmp.data.ReminderDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<ReminderDatabase> {
    val appContext = context.applicationContext
    return Room.databaseBuilder(
        appContext,
        ReminderDatabase::class.java,
        "reminder_database.db"
    )
        .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
}