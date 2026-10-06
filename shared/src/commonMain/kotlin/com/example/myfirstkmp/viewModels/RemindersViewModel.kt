package com.example.myfirstkmp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.models.Quote
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.daos.ReminderDao
import com.example.myfirstkmp.data.repositories.interfaces.AuthRepository
import com.example.myfirstkmp.data.repositories.interfaces.QuoteRepository
import com.example.myfirstkmp.data.repositories.interfaces.RemindersRepository
import com.example.myfirstkmp.helpers.Constants
import com.example.myfirstkmp.helpers.isOverdue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.collections.emptyList
import com.example.myfirstkmp.services.notifications.NotificationScheduler
import com.russhwolf.settings.Settings

sealed interface RemindersAction {
    data class UpdateSearchQuery(val query: String) : RemindersAction
    data class ToggleDone(val reminder: Reminder) : RemindersAction
    data class DeleteReminder(val reminder: Reminder) : RemindersAction
    data object ToggleDarkMode : RemindersAction
}

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModel(
    private val repository: RemindersRepository, 
    private val authRepository: AuthRepository,
    private val quoteRepository: QuoteRepository,
    private val notificationScheduler: NotificationScheduler,
    private val settings: Settings
) : ViewModel() {

    private val _isDarkMode = MutableStateFlow(settings.getBoolean("dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    private val _searchQuery = MutableStateFlow(Constants.EMPTY_STRING)
    val searchQuery: StateFlow<String> = _searchQuery

    private val _quoteOfDay = MutableStateFlow<Quote?>(null)
    val quoteOfDay: StateFlow<Quote?> = _quoteOfDay

    init {
        fetchQuote()
    }

    private fun fetchQuote() {
        viewModelScope.launch {
            quoteRepository.getQuoteOfTheDay().onSuccess { quote ->
                _quoteOfDay.value = quote
            }
        }
    }

    val archivedReminders: StateFlow<List<ReminderDao.DetailedReminder>> = combine(_searchQuery, authRepository.authState) { query, user -> Pair(query, user)}
        .flatMapLatest { (query, user) ->
            val _currentUserId = user?.uid ?: ""
            if (query.isBlank()) {
                repository.getAllArchivedReminders(_currentUserId)
            } else {
                repository.searchByTitle(query, _currentUserId).map { reminders ->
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
    val detailedReminders: StateFlow<List<ReminderDao.DetailedReminder>> = combine(_searchQuery, authRepository.authState) { query, user -> Pair(query, user)}
        .flatMapLatest { (query, user) ->
            val _currentUserId = user?.uid ?: ""
            if (query.isBlank()) {
                repository.getAllDetailedReminders(_currentUserId)
            } else {
                repository.searchByTitle(query, _currentUserId).map { reminders ->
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

    fun onAction(action: RemindersAction) {
        when (action) {
            is RemindersAction.UpdateSearchQuery -> _searchQuery.value = action.query
            is RemindersAction.ToggleDone -> toggleDone(action.reminder)
            is RemindersAction.DeleteReminder -> deleteReminder(action.reminder)
            RemindersAction.ToggleDarkMode -> toggleDarkMode()
        }
    }

    private fun toggleDone(reminder: Reminder) {
        viewModelScope.launch {
            val updatedReminder = reminder.copy(isDone = !reminder.isDone)
            repository.updateReminder(updatedReminder)
            if (updatedReminder.isDone) {
                notificationScheduler.cancel(updatedReminder.id)
            } else if (updatedReminder.dueDate != null) {
                notificationScheduler.schedule(updatedReminder)
            }
        }
    }

    private fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
            notificationScheduler.cancel(reminder.id)
        }
    }

    private fun toggleDarkMode() {
        val newMode = !_isDarkMode.value
        _isDarkMode.value = newMode
        settings.putBoolean("dark_mode", newMode)
    }

    fun isReminderOverdue(reminder: Reminder, currentTimeMillis: Long): Boolean {
        return reminder.isOverdue(currentTimeMillis)
    }
}