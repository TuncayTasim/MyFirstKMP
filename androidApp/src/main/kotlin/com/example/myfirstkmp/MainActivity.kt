package com.example.myfirstkmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.room.Room
import com.example.myfirstkmp.data.ReminderDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val database = Room.databaseBuilder(
            context = applicationContext,
            klass = ReminderDatabase::class.java,
            name = "reminders.db",
        )
            // While learning/prototyping, this tells Room "if the schema changed and you don't
            // have a migration, just drop and recreate the tables" instead of crashing. This
            // WIPES existing data on a schema change - fine for now, NOT what you'd do for a
            // real app with data you care about (there you'd write a real Migration instead).
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

        setContent {
            App(reminderDao = database.reminderDao())
        }
    }
}