package com.example.myfirstkmp.helpers

import com.example.myfirstkmp.data.models.Reminder
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Clock

fun Reminder.isOverdue(currentTimeMillis: Long = Clock.System.now().toEpochMilliseconds()): Boolean {
    val date = dueDate ?: return false
    return try {
        date.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds() < currentTimeMillis
    } catch (e: Exception) {
        false
    }
}