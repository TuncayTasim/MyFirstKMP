package com.example.myfirstkmp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstkmp.data.daos.ReminderDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import com.example.myfirstkmp.data.daos.CategoryDao
import com.example.myfirstkmp.data.daos.PriorityDao
import com.example.myfirstkmp.data.models.Category
import com.example.myfirstkmp.data.models.Priority
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class UpdateReminderViewModel(private val dao: ReminderDao, private  val categoryDao: CategoryDao, private val priorityDao: PriorityDao) : ViewModel() {

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _dueDateText = MutableStateFlow("")
    val dueDateText: StateFlow<String> = _dueDateText.asStateFlow()

    val categories: StateFlow<List<Category>> = categoryDao.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val priorities: StateFlow<List<Priority>> = priorityDao.getAllPriorities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _priority = MutableStateFlow<Priority?>(null)
    val priority: StateFlow<Priority?> = _priority.asStateFlow()

    private val _category = MutableStateFlow<Category?>(null)
    val category: StateFlow<Category?> = _category.asStateFlow()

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
                _priority.value = it.priorityId?.let { id -> priorities.value.find { it.id == id } }
                _category.value = it.categoryId?.let { id -> categories.value.find { it.id == id } }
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

    fun onPrioritySelected(newPriority: Priority?) {
        _priority.value = newPriority
    }

    fun onCategorySelected(newCategory: Category?) {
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
                        priorityId = _priority.value?.id,
                        categoryId = _category.value?.id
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