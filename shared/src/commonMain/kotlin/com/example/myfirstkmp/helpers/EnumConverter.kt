package com.example.myfirstkmp.helpers

import com.example.myfirstkmp.data.enums.ReminderCategory
import com.example.myfirstkmp.data.enums.ReminderPriority

object EnumConverter{
    fun getReminderCategory(categoryId: Long?): String {
        return when (categoryId) {
            1L -> ReminderCategory.WORK.name
            2L -> ReminderCategory.UNIVERSITY.name
            3L -> ReminderCategory.PERSONAL.name
            4L -> ReminderCategory.SPORT.name
            else -> Constants.UNKNOWN
        }
    }

    fun getReminderPriority(priorityId: Long?): String {
        return when (priorityId) {
            1L -> ReminderPriority.HIGH.name
            2L -> ReminderPriority.MEDIUM.name
            3L -> ReminderPriority.LOW.name
            else -> Constants.UNKNOWN
        }
    }
}