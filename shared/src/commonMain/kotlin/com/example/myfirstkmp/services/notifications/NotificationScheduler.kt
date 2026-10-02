package com.example.myfirstkmp.services.notifications

import com.example.myfirstkmp.data.models.Reminder

interface NotificationScheduler {
    fun schedule(reminder: Reminder)
    fun cancel(reminderId: Long)
}
