package com.example.myfirstkmp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.daos.ReminderDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModel(private val dao: ReminderDao) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val reminders: StateFlow<List<Reminder>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                // Return reminders from the JOIN query, extracting just the Reminder part
                dao.getAllRemindersWithCategories()
                    .map { remindersWithCategories ->
                        remindersWithCategories.map { it.reminder }
                    }
            } else {
                // Search query still uses the basic search (you can enhance this later)
                dao.searchByTitle(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // NEW: Expose reminders WITH categories for UI display
    val remindersWithCategories: StateFlow<List<ReminderDao.ReminderWithCategory>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                dao.getAllRemindersWithCategories()
            } else {
                // For search, still filter by title but keep category info
                dao.searchByTitle(query).map { reminders ->
                    reminders.map { reminder ->
                        ReminderDao.ReminderWithCategory(
                            reminder = reminder,
                            category = null  // Simplified: categories not loaded in search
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

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }
}