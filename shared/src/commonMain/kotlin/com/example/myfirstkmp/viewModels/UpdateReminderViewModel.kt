package com.example.myfirstkmp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.myfirstkmp.data.models.Category
import com.example.myfirstkmp.data.models.Priority
import com.example.myfirstkmp.data.repositories.interfaces.AuthRepository
import com.example.myfirstkmp.data.repositories.interfaces.CategoriesRepository
import com.example.myfirstkmp.helpers.Constants
import com.example.myfirstkmp.data.repositories.interfaces.RemindersRepository
import com.example.myfirstkmp.data.repositories.interfaces.PrioritiesRepository
import kotlinx.datetime.LocalDateTime
import com.example.myfirstkmp.services.notifications.NotificationScheduler

sealed interface UpdateReminderAction {
    data class LoadReminder(val id: Long) : UpdateReminderAction
    data class UpdateTitle(val title: String) : UpdateReminderAction
    data class UpdateDescription(val description: String) : UpdateReminderAction
    data class UpdateDueDate(val dueDate: String) : UpdateReminderAction
    data class SelectPriority(val priority: Priority?) : UpdateReminderAction
    data class SelectCategory(val category: Category?) : UpdateReminderAction
    data class SelectRecurrence(val recurrence: String) : UpdateReminderAction
    data object Submit : UpdateReminderAction
}

sealed interface UpdateReminderEffect {
    data object NavigateBack : UpdateReminderEffect
}

data class UpdateReminderState(
    val title: String = Constants.EMPTY_STRING,
    val description: String = Constants.EMPTY_STRING,
    val dueDateText: String = Constants.EMPTY_STRING,
    val selectedPriority: Priority? = null,
    val selectedCategory: Category? = null,
    val selectedRecurrence: String = "NONE",
    val isLoading: Boolean = false,
    val reminderId: Long = 0
)

class UpdateReminderViewModel(
    private val repository: RemindersRepository,
    private val categoryRepository: CategoriesRepository,
    private val priorityRepository: PrioritiesRepository,
    private val authRepository: AuthRepository,
    private val notificationScheduler: NotificationScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(UpdateReminderState())
    val state: StateFlow<UpdateReminderState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<UpdateReminderEffect>()
    val effect: SharedFlow<UpdateReminderEffect> = _effect.asSharedFlow()

    val categories: StateFlow<List<Category>> = categoryRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val priorities: StateFlow<List<Priority>> = priorityRepository.getAllPriorities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onAction(action: UpdateReminderAction) {
        when (action) {
            is UpdateReminderAction.LoadReminder -> loadReminder(action.id)
            is UpdateReminderAction.UpdateTitle -> _state.update { it.copy(title = action.title) }
            is UpdateReminderAction.UpdateDescription -> _state.update { it.copy(description = action.description) }
            is UpdateReminderAction.UpdateDueDate -> _state.update { 
                it.copy(
                    dueDateText = action.dueDate,
                    selectedRecurrence = if (action.dueDate.isBlank()) "NONE" else it.selectedRecurrence
                ) 
            }
            is UpdateReminderAction.SelectPriority -> _state.update { it.copy(selectedPriority = action.priority) }
            is UpdateReminderAction.SelectCategory -> _state.update { it.copy(selectedCategory = action.category) }
            is UpdateReminderAction.SelectRecurrence -> _state.update { 
                it.copy(
                    selectedRecurrence = if (it.dueDateText.isBlank()) "NONE" else action.recurrence
                ) 
            }
            UpdateReminderAction.Submit -> updateReminder()
        }
    }

    private fun loadReminder(id: Long) {
        viewModelScope.launch {
            val currentUserId = authRepository.currentUser?.uid ?: ""
            val reminder = repository.getReminderById(id, currentUserId)
            val allCategories = categoryRepository.getAllCategories().first()
            val allPriorities = priorityRepository.getAllPriorities().first()
            
            reminder?.let { r ->
                _state.update { 
                    it.copy(
                        reminderId = id,
                        title = r.title,
                        description = r.description,
                        dueDateText = r.dueDate?.toString() ?: Constants.EMPTY_STRING,
                        selectedPriority = r.priorityId?.let { pid -> allPriorities.find { p -> p.id == pid } },
                        selectedCategory = r.categoryId?.let { cid -> allCategories.find { c -> c.id == cid } },
                        selectedRecurrence = r.recurrence
                    )
                }
            }
        }
    }

    private fun updateReminder() {
        val currentState = _state.value
        if (currentState.title.isBlank() || currentState.description.isBlank()) return
        
        viewModelScope.launch {
            val currentUserId = authRepository.currentUser?.uid ?: ""
            _state.update { it.copy(isLoading = true) }
            try {
                val parsedDate = currentState.dueDateText.trim()
                    .takeIf { it.isNotEmpty() }
                    ?.let { text -> runCatching { LocalDateTime.parse(text) }.getOrNull() }

                val finalRecurrence = if (parsedDate == null) "NONE" else currentState.selectedRecurrence

                val reminder = repository.getReminderById(currentState.reminderId, currentUserId) ?: return@launch
                val reminderToUpdate = reminder.copy(
                    title = currentState.title,
                    description = currentState.description,
                    dueDate = parsedDate,
                    priorityId = currentState.selectedPriority?.id,
                    categoryId = currentState.selectedCategory?.id,
                    recurrence = finalRecurrence
                )
                repository.updateReminder(reminderToUpdate)
                
                if (reminderToUpdate.dueDate != null) {
                    notificationScheduler.schedule(reminderToUpdate)
                } else {
                    notificationScheduler.cancel(reminderToUpdate.id)
                }
                
                _effect.emit(UpdateReminderEffect.NavigateBack)
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}