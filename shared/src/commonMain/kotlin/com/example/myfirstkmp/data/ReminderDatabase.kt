package com.example.myfirstkmp.data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.myfirstkmp.data.models.Category
import com.example.myfirstkmp.data.models.Reminder
import kotlinx.coroutines.Dispatchers

@Database(entities = [Reminder::class, Category::class], version = 6, exportSchema = true)
@ConstructedBy(ReminderDatabaseConstructor::class)
@TypeConverters(Converters::class)
abstract class ReminderDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun categoryDao(): CategoryDao
}

@Suppress("KotlinNoActualForExpect")
expect object ReminderDatabaseConstructor: RoomDatabaseConstructor<ReminderDatabase> {
    override fun initialize(): ReminderDatabase
}

fun getReminderDatabase(builder: RoomDatabase.Builder<ReminderDatabase>): ReminderDatabase {
    return builder.setDriver(BundledSQLiteDriver()).setQueryCoroutineContext(Dispatchers.IO).build()
}