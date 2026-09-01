package com.example.myfirstkmp.data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.example.myfirstkmp.data.daos.CategoryDao
import com.example.myfirstkmp.data.daos.PriorityDao
import com.example.myfirstkmp.data.daos.ReminderDao
import com.example.myfirstkmp.data.models.Category
import com.example.myfirstkmp.data.models.Priority
import com.example.myfirstkmp.data.models.Reminder
import kotlinx.coroutines.Dispatchers

@Database(entities = [Reminder::class, Category::class, Priority::class], version = 1, exportSchema = true)
@ConstructedBy(ReminderDatabaseConstructor::class)
@TypeConverters(Converters::class)
abstract class ReminderDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun categoryDao(): CategoryDao
    abstract fun priorityDao(): PriorityDao
}

@Suppress("KotlinNoActualForExpect")
expect object ReminderDatabaseConstructor: RoomDatabaseConstructor<ReminderDatabase> {
    override fun initialize(): ReminderDatabase
}

internal val SEED_LOOKUPS = listOf(
    "INSERT INTO categories (id, name) VALUES (1, 'Work')",
    "INSERT INTO categories (id, name) VALUES (2, 'University')",
    "INSERT INTO categories (id, name) VALUES (3, 'Personal')",
    "INSERT INTO categories (id, name) VALUES (4, 'Sport')",
    "INSERT INTO priorities (id, name) VALUES (1, 'High')",
    "INSERT INTO priorities (id, name) VALUES (2, 'Medium')",
    "INSERT INTO priorities (id, name) VALUES (3, 'Low')",
)

fun getReminderDatabase(builder: RoomDatabase.Builder<ReminderDatabase>): ReminderDatabase =
    builder
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(connection: SQLiteConnection) {
                SEED_LOOKUPS.forEach { connection.execSQL(it) }
            }
        })
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()