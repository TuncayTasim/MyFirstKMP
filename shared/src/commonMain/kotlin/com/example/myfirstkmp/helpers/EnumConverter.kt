package com.example.myfirstkmp.helpers

object EnumConverter{
    fun getReminderCategory(categoryId: Long?): String {
        return when (categoryId) {
            2L -> "Work"
            3L -> "University"
            4L -> "Personal"
            5L -> "Sport"
            else -> "Unknown"
        }
    }
}