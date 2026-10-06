package com.example.myfirstkmp.data.repositories.implementations

import com.example.myfirstkmp.data.daos.ReminderDao
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.repositories.interfaces.RemindersRepository
import kotlinx.coroutines.flow.Flow

class RemindersRepositoryImplementation(private  val reminderDao: ReminderDao) :
    RemindersRepository {
    override fun getAllDetailedReminders(userId: String): Flow<List<ReminderDao.DetailedReminder>> {
        return reminderDao.getAllDetailedReminders(userId)
    }

    override fun getAllArchivedReminders(userId: String): Flow<List<ReminderDao.DetailedReminder>> {
        return reminderDao.getAllArchivedReminders(userId)
    }

    override suspend fun getReminderById(id: Long, userId: String): Reminder? {
        return reminderDao.getById(id, userId)
    }

    override suspend fun addReminder(reminder: Reminder): Long {
        return reminderDao.insertReminder(reminder)
    }

    override suspend fun deleteReminder(reminder: Reminder) {
        return reminderDao.deleteReminder(reminder)
    }

    override suspend fun updateReminder(newReminder: Reminder) {
        return reminderDao.updateReminder(newReminder)
    }

    override fun searchByTitle(query: String, userId: String): Flow<List<Reminder>> {
        return reminderDao.searchByTitle(query, userId)
    }

    override fun searchDetailedByTitle(query: String, userId: String): Flow<List<ReminderDao.DetailedReminder>> {
        return reminderDao.searchDetailedByTitle(query, userId)
    }

    override fun searchArchivedDetailedByTitle(query: String, userId: String): Flow<List<ReminderDao.DetailedReminder>> {
        return reminderDao.searchArchivedDetailedByTitle(query, userId)
    }
}