package com.example.myfirstkmp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import com.example.myfirstkmp.R
import com.example.myfirstkmp.views.constants.AppDimensions
import com.example.myfirstkmp.data.enums.RecurrenceType
import com.example.myfirstkmp.viewModels.AddReminderAction
import com.example.myfirstkmp.viewModels.AddReminderEffect
import com.example.myfirstkmp.viewModels.AddReminderViewModel
import java.time.Instant
import java.time.ZoneOffset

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
    var showTimePicker by remember { mutableStateOf(false) }
    var pickedDate by remember { mutableStateOf("") }

    var showTitleError by remember { mutableStateOf(false) }
    var showDescriptionError by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()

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
                title = { Text(stringResource(R.string.new_reminder)) },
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
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppDimensions.dp20, vertical = AppDimensions.dp12)
        ) {
            Text(
                text = stringResource(R.string.add_reminder_subheading),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(AppDimensions.dp24))

            FormSectionLabel(stringResource(R.string.title_section))
            OutlinedTextField(
                value = state.title,
                onValueChange = {
                    viewModel.onAction(AddReminderAction.UpdateTitle(it))
                    if (it.isNotBlank()) showTitleError = false
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading,
                singleLine = true,
                placeholder = { Text(stringResource(R.string.what_to_do_placeholder)) },
                shape = RoundedCornerShape(AppDimensions.dp16)
            )
            if (showTitleError) {
                FormError(stringResource(R.string.please_enter_title))
            }

            Spacer(Modifier.height(AppDimensions.dp18))

            FormSectionLabel(stringResource(R.string.notes_section))
            OutlinedTextField(
                value = state.description,
                onValueChange = {
                    viewModel.onAction(AddReminderAction.UpdateDescription(it))
                    if (it.isNotBlank()) showDescriptionError = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppDimensions.dp112),
                enabled = !state.isLoading,
                placeholder = { Text(stringResource(R.string.add_details_placeholder)) },
                shape = RoundedCornerShape(AppDimensions.dp16)
            )
            if (showDescriptionError) {
                FormError(stringResource(R.string.please_enter_description))
            }

            Spacer(Modifier.height(AppDimensions.dp18))

            FormSectionLabel(stringResource(R.string.when_section))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppDimensions.dp12)
            ) {
                OutlinedTextField(
                    value = pickedDate.ifBlank { state.dueDateText.substringBefore('T') },
                    onValueChange = {},
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = !state.isLoading,
                    label = { Text(stringResource(R.string.date_label)) },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = stringResource(R.string.choose_date)
                            )
                        }
                    },
                    shape = RoundedCornerShape(AppDimensions.dp16)
                )

                OutlinedTextField(
                    value = state.dueDateText.substringAfter('T', ""),
                    onValueChange = {},
                    modifier = Modifier.weight(1f),
                    readOnly = true,
                    enabled = !state.isLoading,
                    label = { Text(stringResource(R.string.time_label)) },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (pickedDate.isNotBlank() ||
                                    state.dueDateText.substringBefore('T').isNotBlank()
                                ) {
                                    showTimePicker = true
                                } else {
                                    showDatePicker = true
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = stringResource(R.string.choose_time)
                            )
                        }
                    },
                    shape = RoundedCornerShape(AppDimensions.dp16)
                )
            }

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
                            }) { Text(stringResource(R.string.continue_label)) }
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
                    title = { Text(stringResource(R.string.choose_a_time)) },
                    text = { TimePicker(state = timePickerState) },
                    confirmButton = {
                        TextButton(onClick = {
                                val date = pickedDate.ifBlank {
                                    state.dueDateText.substringBefore('T')
                                }
                                val time = "%02d:%02d".format(
                                    timePickerState.hour,
                                    timePickerState.minute
                                )
                                if (date.isNotBlank()) {
                                    viewModel.onAction(
                                        AddReminderAction.UpdateDueDate("$date" + "T" + time)
                                    )
                                }
                                showTimePicker = false
                            }
                        ) {
                            Text(stringResource(R.string.save))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.cancel)) }
                    }
                )
            }

            Spacer(Modifier.height(AppDimensions.dp18))

            FormSectionLabel(stringResource(R.string.category_section))
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                OutlinedTextField(
                    value = state.selectedCategory?.name ?: stringResource(R.string.none),
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    readOnly = true,
                    enabled = !state.isLoading,
                    label = { Text(stringResource(R.string.category)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded
                        )
                    },
                    shape = RoundedCornerShape(AppDimensions.dp16)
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

            Spacer(Modifier.height(AppDimensions.dp18))

            FormSectionLabel(stringResource(R.string.recurrence_section))
            val hasDate = state.dueDateText.isNotBlank()
            ExposedDropdownMenuBox(
                expanded = recurrenceExpanded && hasDate,
                onExpandedChange = { if (hasDate && !state.isLoading){ recurrenceExpanded = it }
                }
            ) {
                OutlinedTextField(
                    value = state.selectedRecurrence,
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    readOnly = true,
                    enabled = hasDate && !state.isLoading,
                    label = { Text(stringResource(R.string.repeat)) },
                    supportingText = {
                        if (!hasDate) {
                            Text(stringResource(R.string.choose_date_for_recurrence))
                        }
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = recurrenceExpanded)
                    },
                    shape = RoundedCornerShape(AppDimensions.dp16)
                )

                ExposedDropdownMenu(
                    expanded = recurrenceExpanded && hasDate,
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

            Spacer(Modifier.height(AppDimensions.dp18))

            FormSectionLabel(stringResource(R.string.priority_section))
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                priorities.forEachIndexed { index, priority ->
                    SegmentedButton(
                        selected = state.selectedPriority == priority,
                        onClick = { viewModel.onAction(AddReminderAction.SelectPriority(priority)) },
                        enabled = !state.isLoading,
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = priorities.size
                        )
                    ) {
                        Text(priority.name)
                    }
                }
            }

            Spacer(Modifier.height(AppDimensions.dp24))

            Button(
                onClick = {
                    showTitleError = state.title.isBlank()
                    showDescriptionError = state.description.isBlank()

                    if (!showTitleError && !showDescriptionError) {
                        viewModel.onAction(AddReminderAction.Submit)
                    }
                },
                modifier = Modifier.fillMaxWidth()
                    .height(AppDimensions.dp52),
                enabled = !state.isLoading,
                shape = RoundedCornerShape(AppDimensions.dp16),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(text = stringResource(R.string.add_reminder_action), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(AppDimensions.dp20))
        }
    }
}

@Composable
private fun FormSectionLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(bottom = AppDimensions.dp8),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun FormError(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = AppDimensions.dp4, top = AppDimensions.dp4),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error
    )
}
