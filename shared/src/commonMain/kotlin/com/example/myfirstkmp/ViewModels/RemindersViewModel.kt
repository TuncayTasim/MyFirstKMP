package com.example.myfirstkmp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.ReminderDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RemindersViewModel(private val dao: ReminderDao) : ViewModel() {

    private val _reminders = dao.getAllReminders()

    // Converts the "cold" Flow from the DAO into a "hot" StateFlow that always
    // has a current value the UI can read immediately (starts as an empty list).
    val reminders: StateFlow<List<Reminder>> = _reminders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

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