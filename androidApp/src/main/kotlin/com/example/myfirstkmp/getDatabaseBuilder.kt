package com.example.myfirstkmp

import android.content.Context
import androidx.room.RoomDatabase
import androidx.room.Room
import com.example.myfirstkmp.data.ReminderDatabase
import com.example.myfirstkmp.helpers.Constants

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<ReminderDatabase> {
    val appContext = context.applicationContext
    return Room.databaseBuilder(
        appContext,
        ReminderDatabase::class.java,
        Constants.DATABASE_NAME
    )
        .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
}