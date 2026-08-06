package com.example.myfirstkmp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.ReminderDao
import com.example.myfirstkmp.data.enums.ReminderPriority
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class AddReminderViewModel(private val dao: ReminderDao) : ViewModel() {

    fun addReminder(title: String, description: String, dueDate: LocalDate?, priority: ReminderPriority) {
        if (title.isBlank()) return
        viewModelScope.launch {
            dao.insertReminder(
                Reminder(
                    title = title,
                    description = description,
                    dueDate = dueDate,
                    priority = priority
                )
            )
        }
    }
}