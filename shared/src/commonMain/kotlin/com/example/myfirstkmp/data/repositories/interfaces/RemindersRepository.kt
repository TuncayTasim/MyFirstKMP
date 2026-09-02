package com.example.myfirstkmp.data.repositories.interfaces

import com.example.myfirstkmp.data.daos.ReminderDao
import com.example.myfirstkmp.data.models.Reminder
import kotlinx.coroutines.flow.Flow

interface RemindersRepository {
    fun getAllDetailedReminders(): Flow<List<ReminderDao.DetailedReminder>>
    suspend fun getReminderById(id: Long): Reminder?
    suspend fun addReminder(reminder: Reminder)
    suspend fun deleteReminder(reminder: Reminder)
    suspend fun updateReminder(newReminder: Reminder)

    fun searchByTitle(query: String): Flow<List<Reminder>>
}