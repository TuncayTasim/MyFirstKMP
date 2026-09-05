package com.example.myfirstkmp.views

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.myfirstkmp.viewModels.AddReminderViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.foundation.border
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.Modifier
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.myfirstkmp.shared.R
import com.example.myfirstkmp.views.theme.AppDimensions

@Composable
fun AddReminderScreen(
    viewModel: AddReminderViewModel,
    navController: NavController,
) {
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val dueDateText by viewModel.dueDateText.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val success by viewModel.addReminderSuccess.collectAsState()

    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    val priorities by viewModel.priorities.collectAsState()
    val selectedPriority by viewModel.selectedPriority.collectAsState()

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
    Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.add_reminder_page_title)) },
                    navigationIcon = {
                        IconButton(onClick = navController::popBackStack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                )
            }
        ){ paddingValues ->
        Column(
            modifier = Modifier.padding(top = paddingValues.calculateTopPadding()).fillMaxWidth()
        ) {
            TextField(
                value = title,
                onValueChange = viewModel::onTitleChange,
                label = { Text(stringResource(R.string.new_reminder)) },
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingSmall)
                    .border(AppDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !isLoading
            )
            TextField(
                value = description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text(stringResource(R.string.description)) },
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingSmall)
                    .border(AppDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !isLoading
            )
            TextField(
                value = dueDateText,
                onValueChange = viewModel::onDueDateChange,
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Select Due Date"
                        )
                    }
                },
                label = { Text(stringResource(R.string.due_date_format)) },
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingSmall)
                    .border(AppDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !isLoading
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
            Row(
                modifier = Modifier.padding(AppDimensions.paddingSmall)
            ) {
                Text(stringResource(R.string.category_label))
                Button(
                    onClick = { categoryExpanded = true },
                    enabled = categories.isNotEmpty(),
                    modifier = Modifier.padding(AppDimensions.paddingSmall),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Choose category: ${selectedCategory?.name ?: "None"}")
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
            Row(
                modifier = Modifier.padding(AppDimensions.paddingSmall)
            ) {
                Text(stringResource(R.string.priority_label))
                Button(
                    onClick = { priorityExpanded = true },
                    enabled= priorities.isNotEmpty(),
                    modifier = Modifier.padding(AppDimensions.paddingSmall),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Choose priority: ${selectedPriority?.name ?: "None"}")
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
                onClick = viewModel::addReminder,
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingLarge),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(AppDimensions.progressIndicatorSize))
                } else {
                    Text(stringResource(R.string.add_reminder_button))
                }
            }
        }
    }
}