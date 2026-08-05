package com.example.myfirstkmp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.Reminder
import com.example.myfirstkmp.data.ReminderDao
import com.example.myfirstkmp.data.ReminderDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class RemindersViewModel(reminderDatabase: ReminderDatabase) : ViewModel() {

    private val dao = reminderDatabase.reminderDao()
    private val _reminders = dao.getAllReminders()

    // Converts the "cold" Flow from the DAO into a "hot" StateFlow that always
    // has a current value the UI can read immediately (starts as an empty list).
    val reminders: StateFlow<List<Reminder>> = _reminders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun addReminder(title: String, description: String, dueDate: LocalDate?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            dao.insertReminder(Reminder(title = title, description = description, dueDate = dueDate))
        }
    }

    fun toggleDone(reminder: Reminder) {
        viewModelScope.launch {
            // .copy() creates a NEW Reminder object with just `isDone` flipped —
            // like a C# 9 record "with" expression: reminder with { IsDone = !reminder.IsDone }
            dao.updateReminder(reminder.copy(isDone = !reminder.isDone))
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            dao.deleteReminder(reminder)
        }
    }
}