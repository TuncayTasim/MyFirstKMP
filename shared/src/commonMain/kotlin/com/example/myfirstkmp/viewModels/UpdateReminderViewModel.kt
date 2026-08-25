package com.example.myfirstkmp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.ReminderDao
import com.example.myfirstkmp.data.enums.ReminderPriority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class UpdateReminderViewModel(private val dao: ReminderDao) : ViewModel() {

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _dueDateText = MutableStateFlow("")
    val dueDateText: StateFlow<String> = _dueDateText.asStateFlow()

    private val _priority = MutableStateFlow(ReminderPriority.LOW)
    val priority: StateFlow<ReminderPriority> = _priority.asStateFlow()

    private val _category = MutableStateFlow<Long?>(null)
    val category: StateFlow<Long?> = _category.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _updateSuccess = MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _updateSuccess.asStateFlow()

    private var reminderId: Long = 0

    fun loadReminder(id: Long) {
        reminderId = id
        viewModelScope.launch {
            val reminder = dao.getById(id)
            reminder?.let {
                _title.value = it.title
                _description.value = it.description
                _dueDateText.value = it.dueDate?.toString() ?: ""
                _priority.value = it.priority
                _category.value = it.categoryId
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _title.value = newTitle
    }

    fun onDescriptionChange(newDescription: String) {
        _description.value = newDescription
    }

    fun onDueDateChange(newDueDate: String) {
        _dueDateText.value = newDueDate
    }

    fun onPriorityChange(newPriority: ReminderPriority) {
        _priority.value = newPriority
    }

    fun onCategoryChange(newCategory: Long?) {
        _category.value = newCategory
    }

    fun updateReminder() {
        if (_title.value.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val parsedDate = _dueDateText.value.trim()
                    .takeIf { it.isNotEmpty() }
                    ?.let { text -> runCatching { LocalDate.parse(text) }.getOrNull() }

                val reminder = dao.getById(reminderId) ?: return@launch
                dao.updateReminder(
                    reminder.copy(
                        title = _title.value,
                        description = _description.value,
                        dueDate = parsedDate,
                        priority = _priority.value,
                        categoryId = _category.value
                    )
                )
                _updateSuccess.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetSuccessState() {
        _updateSuccess.value = false
    }
}