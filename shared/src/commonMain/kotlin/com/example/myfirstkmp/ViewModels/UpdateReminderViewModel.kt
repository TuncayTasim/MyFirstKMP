package com.example.myfirstkmp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.ReminderDao
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class UpdateReminderViewModel(private val dao: ReminderDao) : ViewModel() {

    fun updateReminder(reminderId: Long, newTitle: String, newDescription: String, newDueDate: LocalDate?) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            val reminder = dao.getById(reminderId) ?: return@launch
            dao.updateReminder(
                reminder.copy(
                    title = newTitle,
                    description = newDescription,
                    dueDate = newDueDate
                )
            )
        }
    }

    suspend fun loadReminder(id: Long) = dao.getById(id)
}