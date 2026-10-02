package com.example.myfirstkmp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.models.Category
import com.example.myfirstkmp.data.models.Priority
import com.example.myfirstkmp.data.repositories.interfaces.AuthRepository
import com.example.myfirstkmp.data.repositories.interfaces.CategoriesRepository
import com.example.myfirstkmp.data.repositories.interfaces.PrioritiesRepository
import com.example.myfirstkmp.data.repositories.interfaces.RemindersRepository
import com.example.myfirstkmp.helpers.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.myfirstkmp.services.notifications.NotificationScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime

class AddReminderViewModel(
    private val repository: RemindersRepository,
    private val categoryRepository: CategoriesRepository,
    private val priorityRepository: PrioritiesRepository,
    private val authRepository: AuthRepository,
    private val notificationScheduler: NotificationScheduler
) : ViewModel() {

    // UI State
    private val _title = MutableStateFlow(Constants.EMPTY_STRING)
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow(Constants.EMPTY_STRING)
    val description: StateFlow<String> = _description.asStateFlow()

    private val _dueDateText = MutableStateFlow(Constants.EMPTY_STRING)
    val dueDateText: StateFlow<String> = _dueDateText.asStateFlow()

    val categories: StateFlow<List<Category>> = categoryRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val priorities: StateFlow<List<Priority>> = priorityRepository.getAllPriorities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _priority = MutableStateFlow<Priority?>(null)
    val selectedPriority: StateFlow<Priority?> = _priority.asStateFlow()

    private val _category = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _category.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _addReminderSuccess = MutableStateFlow(false)
    val addReminderSuccess: StateFlow<Boolean> = _addReminderSuccess.asStateFlow()

    fun onTitleChange(newTitle: String) {
        _title.value = newTitle
    }

    fun onDescriptionChange(newDescription: String) {
        _description.value = newDescription
    }

    fun onDueDateChange(newDueDate: String) {
        _dueDateText.value = newDueDate
    }

    fun onPrioritySelected(newPriority: Priority?) {
        _priority.value = newPriority
    }

    fun onCategorySelected(newCategory: Category?){
        _category.value = newCategory
    }

    fun addReminder() {
        if (_title.value.isBlank()) return
        viewModelScope.launch {
            val _currentUserId = authRepository.currentUser?.uid ?: ""
            _isLoading.value = true
            try {
                val parsedDate = _dueDateText.value.trim()
                    .takeIf { it.isNotEmpty() }
                    ?.let { text -> runCatching { LocalDateTime.parse(text) }.getOrNull() }

                val reminder = Reminder(
                    userId = _currentUserId,
                    title = _title.value,
                    description = _description.value,
                    dueDate = parsedDate,
                    priorityId = _priority.value?.id,
                    categoryId = _category.value?.id
                )
                val newId = repository.addReminder(reminder)
                
                if (reminder.dueDate != null) {
                    notificationScheduler.schedule(reminder.copy(id = newId))
                }

                // Reset state and signal success
                _title.value = Constants.EMPTY_STRING
                _description.value = Constants.EMPTY_STRING
                _dueDateText.value = Constants.EMPTY_STRING
                _priority.value = null
                _category.value = null
                _addReminderSuccess.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetSuccessState() {
        _addReminderSuccess.value = false
    }
}