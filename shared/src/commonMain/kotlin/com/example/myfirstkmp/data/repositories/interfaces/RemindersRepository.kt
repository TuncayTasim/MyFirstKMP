package com.example.myfirstkmp.data.repositories.interfaces

import com.example.myfirstkmp.data.daos.ReminderDao
import com.example.myfirstkmp.data.models.Reminder
import kotlinx.coroutines.flow.Flow

interface RemindersRepository {
    fun getAllDetailedReminders(userId: String): Flow<List<ReminderDao.DetailedReminder>>
    fun getAllArchivedReminders(userId: String): Flow<List<ReminderDao.DetailedReminder>>
    suspend fun getReminderById(id: Long, userId: String): Reminder?
    suspend fun addReminder(reminder: Reminder): Long
    suspend fun deleteReminder(reminder: Reminder)
    suspend fun updateReminder(newReminder: Reminder)

    fun searchByTitle(query: String, userId: String): Flow<List<Reminder>>
    fun searchDetailedByTitle(query: String, userId: String): Flow<List<ReminderDao.DetailedReminder>>
    fun searchArchivedDetailedByTitle(query: String, userId: String): Flow<List<ReminderDao.DetailedReminder>>
}