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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update

sealed interface AddReminderAction {
    data class UpdateTitle(val title: String) : AddReminderAction
    data class UpdateDescription(val description: String) : AddReminderAction
    data class UpdateDueDate(val dueDate: String) : AddReminderAction
    data class SelectPriority(val priority: Priority?) : AddReminderAction
    data class SelectCategory(val category: Category?) : AddReminderAction
    data class SelectRecurrence(val recurrence: String) : AddReminderAction
    data object Submit : AddReminderAction
}

sealed interface AddReminderEffect {
    data object NavigateBack : AddReminderEffect
}

data class AddReminderState(
    val title: String = Constants.EMPTY_STRING,
    val description: String = Constants.EMPTY_STRING,
    val dueDateText: String = Constants.EMPTY_STRING,
    val selectedPriority: Priority? = null,
    val selectedCategory: Category? = null,
    val selectedRecurrence: String = "NONE",
    val isLoading: Boolean = false
)

class AddReminderViewModel(
    private val repository: RemindersRepository,
    private val categoryRepository: CategoriesRepository,
    private val priorityRepository: PrioritiesRepository,
    private val authRepository: AuthRepository,
    private val notificationScheduler: NotificationScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(AddReminderState())
    val state: StateFlow<AddReminderState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AddReminderEffect>()
    val effect: SharedFlow<AddReminderEffect> = _effect.asSharedFlow()

    val categories: StateFlow<List<Category>> = categoryRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val priorities: StateFlow<List<Priority>> = priorityRepository.getAllPriorities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onAction(action: AddReminderAction) {
        when (action) {
            is AddReminderAction.UpdateTitle -> _state.update { it.copy(title = action.title) }
            is AddReminderAction.UpdateDescription -> _state.update { it.copy(description = action.description) }
            is AddReminderAction.UpdateDueDate -> _state.update { 
                it.copy(
                    dueDateText = action.dueDate,
                    selectedRecurrence = if (action.dueDate.isBlank()) "NONE" else it.selectedRecurrence
                ) 
            }
            is AddReminderAction.SelectPriority -> _state.update { it.copy(selectedPriority = action.priority) }
            is AddReminderAction.SelectCategory -> _state.update { it.copy(selectedCategory = action.category) }
            is AddReminderAction.SelectRecurrence -> _state.update { 
                it.copy(
                    selectedRecurrence = if (it.dueDateText.isBlank()) "NONE" else action.recurrence
                ) 
            }
            AddReminderAction.Submit -> submitReminder()
        }
    }

    private fun submitReminder() {
        if (_state.value.title.isBlank() || _state.value.description.isBlank()) return
        viewModelScope.launch {
            val currentUserId = authRepository.currentUser?.uid ?: ""
            _state.update { it.copy(isLoading = true) }
            try {
                val currentState = _state.value
                val parsedDate = currentState.dueDateText.trim()
                    .takeIf { it.isNotEmpty() }
                    ?.let { text -> runCatching { LocalDateTime.parse(text) }.getOrNull() }

                val finalRecurrence = if (parsedDate == null) "NONE" else currentState.selectedRecurrence

                val reminder = Reminder(
                    userId = currentUserId,
                    title = currentState.title,
                    description = currentState.description,
                    dueDate = parsedDate,
                    priorityId = currentState.selectedPriority?.id,
                    categoryId = currentState.selectedCategory?.id,
                    recurrence = finalRecurrence
                )
                val newId = repository.addReminder(reminder)
                
                if (reminder.dueDate != null) {
                    notificationScheduler.schedule(reminder.copy(id = newId))
                }

                _effect.emit(AddReminderEffect.NavigateBack)
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}