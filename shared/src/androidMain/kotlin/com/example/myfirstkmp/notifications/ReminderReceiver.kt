package com.example.myfirstkmp.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.myfirstkmp.data.daos.ReminderDao
import com.example.myfirstkmp.data.enums.RecurrenceType
import com.example.myfirstkmp.helpers.nextRecurrenceDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class ReminderReceiver : BroadcastReceiver(), KoinComponent {

    private val reminderDao: ReminderDao by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("REMINDER_ID", 0)
        val title = intent.getStringExtra("REMINDER_TITLE") ?: "Reminder"
        val desc = intent.getStringExtra("REMINDER_DESC") ?: ""
        val recurrenceName = intent.getStringExtra("REMINDER_RECURRENCE") ?: "NONE"

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "reminder_channel",
                "Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }
        
        val notificationText = if (recurrenceName != "NONE") {
            "🔁 $recurrenceName\n$desc"
        } else {
            desc
        }

        val iconResId = context.resources.getIdentifier("ic_notification_reminder", "drawable", context.packageName)
        val smallIcon = if (iconResId != 0) iconResId else context.applicationInfo.icon

        val notification = NotificationCompat.Builder(context, "reminder_channel")
            .setSmallIcon(smallIcon)
            .setContentTitle(title)
            .setContentText(notificationText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notificationText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(id.toInt(), notification)

        val recurrence = try {
            RecurrenceType.valueOf(recurrenceName)
        } catch (e: Exception) {
            RecurrenceType.NONE
        }

        if (recurrence != RecurrenceType.NONE && id > 0) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val existingReminder = reminderDao.getByIdRaw(id)
                    if (existingReminder != null && existingReminder.dueDate != null) {
                        val nextDueDate = existingReminder.dueDate.nextRecurrenceDate(recurrence)
                        val updatedReminder = existingReminder.copy(dueDate = nextDueDate)
                        reminderDao.updateReminder(updatedReminder)
                        
                        val scheduler = AndroidNotificationScheduler(context)
                        scheduler.schedule(updatedReminder)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
