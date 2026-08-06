package com.example.myfirstkmp.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myfirstkmp.data.enums.ReminderPriority
import kotlinx.datetime.LocalDate

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: LocalDate? = null,
    val isDone: Boolean = false,
    val priority: ReminderPriority = ReminderPriority.LOW
)

