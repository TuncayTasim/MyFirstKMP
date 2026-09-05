package com.example.myfirstkmp.views

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.myfirstkmp.shared.R
import com.example.myfirstkmp.viewModels.UpdateReminderViewModel
import com.example.myfirstkmp.views.theme.AppDimensions

@Composable
fun UpdateReminderScreen(
    viewModel: UpdateReminderViewModel,
    navController: NavController,
) {
    val newTitle by viewModel.title.collectAsState()
    val newDescription by viewModel.description.collectAsState()
    val newDueDateText by viewModel.dueDateText.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val success by viewModel.updateSuccess.collectAsState()

    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.category.collectAsState()

    val priorities by viewModel.priorities.collectAsState()
    val selectedPriority by viewModel.priority.collectAsState()

    var categoryExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()


    LaunchedEffect(success) {
        if (success) {
            viewModel.resetSuccessState()
            navController.popBackStack()
        }
    }

    Scaffold { paddingValues ->
        Column(modifier = Modifier.fillMaxWidth().padding(top = paddingValues.calculateTopPadding())) {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.update_reminder_page_title))
                },
                navigationIcon = {
                    IconButton(onClick = navController::popBackStack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
            TextField(
                value = newTitle,
                onValueChange = viewModel::onTitleChange,
                label = { Text(stringResource(R.string.update_reminder)) },
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingSmall)
                    .border(AppDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
            )
            TextField(
                value = newDescription,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text(stringResource(R.string.description)) },
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingSmall)
                    .border(AppDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large
            )
            TextField(
                value = newDueDateText,
                onValueChange = viewModel::onDueDateChange,
                label = { Text(stringResource(R.string.due_date_format)) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Select Due Date"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingSmall)
                    .border(AppDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large
            )
            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let { millis ->
                                    val dateString = java.time.Instant.ofEpochMilli(millis)
                                        .atZone(java.time.ZoneOffset.UTC)
                                        .toLocalDate()
                                        .toString()
                                    viewModel.onDueDateChange(dateString)
                                }
                                showDatePicker = false
                            }
                        ) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancel")
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }
            Row {
                Text(stringResource(R.string.category_label))
                Button(
                    onClick = { categoryExpanded = true },
                    enabled = categories.isNotEmpty(),
                    modifier = Modifier.padding(AppDimensions.paddingSmall),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Update category: ${selectedCategory?.name ?: "None"}")
                }

                DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.none)) },
                        onClick = { viewModel.onCategorySelected(null); categoryExpanded = false }
                    )
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = { viewModel.onCategorySelected(category); categoryExpanded = false }
                        )
                    }
                }
            }
            Row {
                Text(stringResource(R.string.priority_label))
                Button(
                    onClick = { priorityExpanded = true },
                    enabled = priorities.isNotEmpty(),
                    modifier = Modifier.padding(AppDimensions.paddingSmall),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Update priority: ${selectedPriority?.name ?: "None"}")
                }
                DropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.none)) },
                        onClick = { viewModel.onPrioritySelected(null); priorityExpanded = false }
                    )
                    priorities.forEach { priority ->
                        DropdownMenuItem(
                            text = { Text(priority.name) },
                            onClick = { viewModel.onPrioritySelected(priority); priorityExpanded = false }
                        )
                    }
                }
            }
            Button(
                onClick = viewModel::updateReminder,  // ← CHANGED: was onUpdateReminder()
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingLarge),
                enabled = !isLoading  // ← ADDED
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(AppDimensions.progressIndicatorSize))
                } else {
                    Text(stringResource(R.string.update_reminder_button))
                }
            }
        }
    }
}