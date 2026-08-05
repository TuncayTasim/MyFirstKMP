package com.example.myfirstkmp.data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

@Database(entities = [Reminder::class], version = 2, exportSchema = true)
@ConstructedBy(ReminderDatabaseConstructor::class)
@TypeConverters(Converters::class)
abstract class ReminderDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
}

@Suppress("KotlinNoActualForExpect")
expect object ReminderDatabaseConstructor: RoomDatabaseConstructor<ReminderDatabase> {
    override fun initialize(): ReminderDatabase
}

fun getReminderDatabase(builder: RoomDatabase.Builder<ReminderDatabase>): ReminderDatabase {
    return builder.setDriver(BundledSQLiteDriver()).setQueryCoroutineContext(Dispatchers.IO).build()
}