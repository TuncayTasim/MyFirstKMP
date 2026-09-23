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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.myfirstkmp.R
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.example.myfirstkmp.viewModels.AddReminderViewModel
import com.example.myfirstkmp.views.theme.AppDimensions
import java.time.ZoneOffset
import java.time.Instant


@OptIn(ExperimentalMaterial3Api::class)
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

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var showTimePicker by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState()

    var pickedDate by remember { mutableStateOf("") }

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
                label = { Text(stringResource(R.string.due_date_time_format)) },
                modifier = Modifier.fillMaxWidth().padding(AppDimensions.paddingSmall)
                    .border(AppDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !isLoading
            )
            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                pickedDate = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()
                                    .toString()
                            }
                            showDatePicker = false
                            showTimePicker = true
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            if (showTimePicker) {
                AlertDialog(
                    onDismissRequest = { showTimePicker = false },
                    title = { Text("Select time") },
                    text = { TimePicker(state = timePickerState) },
                    confirmButton = {
                        TextButton(onClick = {
                            val time =
                                "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
                            viewModel.onDueDateChange("${pickedDate}T${time}")  // "2026-09-16T17:30"
                            showTimePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                    }
                )
            }
            Row(
                modifier = Modifier.padding(AppDimensions.paddingSmall)
            ) {
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    TextField(
                        value = selectedCategory?.name ?: "None",
                        onValueChange = {},
                        readOnly = true, // Prevents typing
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        colors = ExposedDropdownMenuDefaults.textFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None") },
                            onClick = {
                                viewModel.onCategorySelected(null)
                                categoryExpanded = false
                            }
                        )
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    viewModel.onCategorySelected(category)
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }
            Text("Priority:", modifier = Modifier.align(Alignment.CenterHorizontally), textAlign = TextAlign.Center)
            Row(
                modifier = Modifier.padding(AppDimensions.paddingSmall)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                priorities.forEachIndexed { index, priority ->
                    SegmentedButton(
                        selected = selectedPriority == priority,
                        onClick = { viewModel.onPrioritySelected(priority) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = priorities.size)
                    ) {
                        Text(priority.name)
                    }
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