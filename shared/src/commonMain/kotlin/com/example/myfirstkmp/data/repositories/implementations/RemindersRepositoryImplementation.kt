package com.example.myfirstkmp.data.repositories.implementations

import com.example.myfirstkmp.data.daos.ReminderDao
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.repositories.interfaces.RemindersRepository
import kotlinx.coroutines.flow.Flow

class RemindersRepositoryImplementation(private  val reminderDao: ReminderDao) :
    RemindersRepository {
    override fun getAllDetailedReminders(): Flow<List<ReminderDao.DetailedReminder>> {
        return reminderDao.getAllDetailedReminders()
    }

    override suspend fun getReminderById(id: Long): Reminder? {
        return reminderDao.getById(id)
    }

    override suspend fun addReminder(reminder: Reminder) {
        return reminderDao.insertReminder(reminder)
    }

    override suspend fun deleteReminder(reminder: Reminder) {
        return reminderDao.deleteReminder(reminder)
    }

    override suspend fun updateReminder(newReminder: Reminder) {
        return reminderDao.updateReminder(newReminder)
    }

    override fun searchByTitle(query: String): Flow<List<Reminder>> {
        return reminderDao.searchByTitle(query)
    }
}