package com.example.myfirstkmp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.daos.ReminderDao
import com.example.myfirstkmp.data.repositories.interfaces.RemindersRepository
import com.example.myfirstkmp.helpers.Constants
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModel(private val repository: RemindersRepository) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    private val _searchQuery = MutableStateFlow(Constants.EMPTY_STRING)
    val searchQuery: StateFlow<String> = _searchQuery

    val reminders: StateFlow<List<Reminder>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllDetailedReminders()
                    .map { detailedReminders ->
                        detailedReminders.map { it.reminder }
                    }
            } else {
                repository.searchByTitle(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val detailedReminders: StateFlow<List<ReminderDao.DetailedReminder>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllDetailedReminders()
            } else {
                repository.searchByTitle(query).map { reminders ->
                    reminders.map { reminder ->
                        ReminderDao.DetailedReminder(
                            reminder = reminder,
                            category = null,
                            priority = null
                        )
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    fun toggleDone(reminder: Reminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder.copy(isDone = !reminder.isDone))
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }
}