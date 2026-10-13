package com.example.myfirstkmp.helpers

import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.enums.RecurrenceType
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

fun Reminder.isOverdue(currentTimeMillis: Long = Clock.System.now().toEpochMilliseconds()): Boolean {
    val date = dueDate ?: return false
    return try {
        date.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds() < currentTimeMillis
    } catch (e: Exception) {
        false
    }
}

fun LocalDateTime.formatForDisplay(): String {
    val day = this.day.toString().padStart(2, '0')
    val month = this.month.number.toString().padStart(2, '0')
    val year = this.year.toString()
    val hour = this.hour.toString().padStart(2, '0')
    val minute = this.minute.toString().padStart(2, '0')
    return "$day/$month/$year $hour:$minute"
}

fun LocalDateTime.nextRecurrenceDate(recurrence: RecurrenceType): LocalDateTime {
    val instant = this.toInstant(TimeZone.currentSystemDefault())
    val period = when (recurrence) {
        RecurrenceType.DAILY -> DateTimeUnit.DAY
        RecurrenceType.WEEKLY -> DateTimeUnit.WEEK
        RecurrenceType.MONTHLY -> DateTimeUnit.MONTH
        RecurrenceType.YEARLY -> DateTimeUnit.YEAR
        RecurrenceType.NONE -> return this
    }
    return instant.plus(1, period, TimeZone.currentSystemDefault()).toLocalDateTime(TimeZone.currentSystemDefault())
}