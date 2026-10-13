package com.example.myfirstkmp.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
        entity = Priority::class,
        parentColumns = ["id"],
        childColumns = ["priorityId"],
        onDelete = ForeignKey.SET_NULL
)
    ]
)
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val title: String,
    val description: String,
    val dueDate: LocalDateTime? = null,
    val isDone: Boolean = false,
    val priorityId: Long? = null,
    val categoryId: Long? = null,
    val recurrence: String = "NONE"
)
