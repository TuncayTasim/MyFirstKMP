package com.example.myfirstkmp.views

import androidx.compose.animation.AnimatedVisibility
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
import com.example.myfirstkmp.viewModels.AddReminderAction
import com.example.myfirstkmp.viewModels.AddReminderEffect
import com.example.myfirstkmp.views.theme.LocalAppDimensions
import java.time.ZoneOffset
import java.time.Instant
import com.example.myfirstkmp.data.enums.RecurrenceType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReminderScreen(
    viewModel: AddReminderViewModel,
    navController: NavController,
) {
    val state by viewModel.state.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val priorities by viewModel.priorities.collectAsState()

    var categoryExpanded by remember { mutableStateOf(false) }
    var recurrenceExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    var showTimePicker by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState()
    var pickedDate by remember { mutableStateOf("") }
    var showTitleError by remember { mutableStateOf(false) }
    var showDescriptionError by remember { mutableStateOf(false) }
    val appDimensions = LocalAppDimensions.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AddReminderEffect.NavigateBack -> navController.popBackStack()
            }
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
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ){ paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).fillMaxWidth()
        ) {
            TextField(
                value = state.title,
                onValueChange = { 
                    viewModel.onAction(AddReminderAction.UpdateTitle(it))
                    if (it.isNotBlank()) showTitleError = false
                },
                label = { Text(stringResource(R.string.new_reminder)) },
                modifier = Modifier.fillMaxWidth().padding(appDimensions.paddingSmall)
                    .border(appDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !state.isLoading
            )
            AnimatedVisibility(visible = showTitleError) {
                Text(
                    text = stringResource(R.string.error_title_empty),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = appDimensions.paddingMedium, bottom = appDimensions.paddingSmall)
                )
            }
            TextField(
                value = state.description,
                onValueChange = { 
                    viewModel.onAction(AddReminderAction.UpdateDescription(it))
                    if (it.isNotBlank()) showDescriptionError = false
                },
                label = { Text(stringResource(R.string.description)) },
                modifier = Modifier.fillMaxWidth().padding(appDimensions.paddingSmall)
                    .border(appDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !state.isLoading
            )
            AnimatedVisibility(visible = showDescriptionError) {
                Text(
                    text = stringResource(R.string.error_description_empty),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = appDimensions.paddingMedium, bottom = appDimensions.paddingSmall)
                )
            }
            TextField(
                value = state.dueDateText,
                onValueChange = { viewModel.onAction(AddReminderAction.UpdateDueDate(it)) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = stringResource(R.string.due_date_time_format)
                        )
                    }
                },
                label = { Text(stringResource(R.string.due_date_time_format)) },
                modifier = Modifier.fillMaxWidth().padding(appDimensions.paddingSmall)
                    .border(appDimensions.borderThin, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !state.isLoading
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
                        }) { Text(stringResource(R.string.ok)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            if (showTimePicker) {
                AlertDialog(
                    onDismissRequest = { showTimePicker = false },
                    title = { Text(stringResource(R.string.select_time)) },
                    text = { TimePicker(state = timePickerState) },
                    confirmButton = {
                        TextButton(onClick = {
                            val time = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
                            viewModel.onAction(AddReminderAction.UpdateDueDate("${pickedDate}T${time}"))
                            showTimePicker = false
                        }) { Text(stringResource(R.string.ok)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.cancel)) }
                    }
                )
            }
            Row(
                modifier = Modifier.padding(appDimensions.paddingSmall)
            ) {
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    TextField(
                        value = state.selectedCategory?.name ?: stringResource(R.string.none),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.category)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        colors = ExposedDropdownMenuDefaults.textFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.none)) },
                            onClick = {
                                viewModel.onAction(AddReminderAction.SelectCategory(null))
                                categoryExpanded = false
                            }
                        )
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    viewModel.onAction(AddReminderAction.SelectCategory(category))
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }
            
            Row(
                modifier = Modifier.padding(appDimensions.paddingSmall)
            ) {
                val isDateSet = state.dueDateText.isNotBlank()
                Column(modifier = Modifier.fillMaxWidth()) {
                    ExposedDropdownMenuBox(
                        expanded = recurrenceExpanded && isDateSet,
                        onExpandedChange = { if (isDateSet) recurrenceExpanded = it }
                    ) {
                        TextField(
                            value = state.selectedRecurrence,
                            onValueChange = {},
                            readOnly = true,
                            enabled = isDateSet,
                            label = { Text("Recurrence") },
                            supportingText = {
                                if (!isDateSet) {
                                    Text(
                                        text = "Select a due date first to enable recurrence",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            trailingIcon = {
                                if (isDateSet) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = recurrenceExpanded)
                                }
                            },
                            colors = ExposedDropdownMenuDefaults.textFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )

                        if (isDateSet) {
                            ExposedDropdownMenu(
                                expanded = recurrenceExpanded,
                                onDismissRequest = { recurrenceExpanded = false }
                            ) {
                                RecurrenceType.entries.forEach { recurrence ->
                                    DropdownMenuItem(
                                        text = { Text(recurrence.name) },
                                        onClick = {
                                            viewModel.onAction(AddReminderAction.SelectRecurrence(recurrence.name))
                                            recurrenceExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Text(stringResource(R.string.priority_label), modifier = Modifier.align(Alignment.CenterHorizontally), textAlign = TextAlign.Center)
            Row(
                modifier = Modifier.padding(appDimensions.paddingSmall)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    priorities.forEachIndexed { index, priority ->
                        SegmentedButton(
                            selected = state.selectedPriority == priority,
                            onClick = { viewModel.onAction(AddReminderAction.SelectPriority(priority)) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = priorities.size)
                        ) {
                            Text(priority.name)
                        }
                    }
                }
            }
            Button(
                onClick = { 
                    var hasError = false
                    if (state.title.isBlank()) {
                        showTitleError = true
                        hasError = true
                    } else {
                        showTitleError = false
                    }
                    if (state.description.isBlank()) {
                        showDescriptionError = true
                        hasError = true
                    } else {
                        showDescriptionError = false
                    }
                    if (!hasError) {
                        viewModel.onAction(AddReminderAction.Submit)
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(appDimensions.paddingLarge),
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(appDimensions.progressIndicatorSize))
                } else {
                    Text(stringResource(R.string.add_reminder_button))
                }
            }
        }
    }
}