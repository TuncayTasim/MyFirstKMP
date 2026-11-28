package com.example.myfirstkmp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.myfirstkmp.views.constants.AppDimensions
import com.example.myfirstkmp.views.constants.AppOpacity
import com.example.myfirstkmp.R
import com.example.myfirstkmp.data.enums.RecurrenceType
import com.example.myfirstkmp.viewModels.UpdateReminderAction
import com.example.myfirstkmp.viewModels.UpdateReminderEffect
import com.example.myfirstkmp.viewModels.UpdateReminderViewModel
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateReminderScreen(
    viewModel: UpdateReminderViewModel,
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
                UpdateReminderEffect.NavigateBack -> navController.popBackStack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.update_reminder_page_title)) },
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
    ) { insets ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(insets),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = AppDimensions.dp20,
                vertical = AppDimensions.dp16
            ),
            verticalArrangement = Arrangement.spacedBy(AppDimensions.dp14)
        ) {
            item {
                Column {
                    Spacer(Modifier.height(AppDimensions.dp5))
                    Text(
                        text = stringResource(R.string.edit_your_reminder),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.dp12)) {
                    FormSectionLabel(stringResource(R.string.title_section))
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = {
                            viewModel.onAction(UpdateReminderAction.UpdateTitle(it))
                            if (it.isNotBlank()) showTitleError = false
                        },
                        label = { Text(stringResource(R.string.update_reminder)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(AppDimensions.dp16),
                        colors = softFieldColors(),
                        singleLine = true,
                        isError = showTitleError
                    )
                    if (showTitleError) FormError(stringResource(R.string.error_title_empty))

                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.dp12)) {
                    FormSectionLabel(stringResource(R.string.description_section))
                    OutlinedTextField(
                        value = state.description,
                        onValueChange = {
                            viewModel.onAction(UpdateReminderAction.UpdateDescription(it))
                            if (it.isNotBlank()) showDescriptionError = false
                        },
                        label = { Text(stringResource(R.string.description)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(AppDimensions.dp16),
                        colors = softFieldColors(),
                        minLines = 3,
                        maxLines = 5,
                        isError = showDescriptionError
                    )
                    if (showDescriptionError) FormError(stringResource(R.string.error_description_empty))
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.dp12)) {
                    FormSectionLabel(stringResource(R.string.date_time_section))
                    OutlinedTextField(
                        value = state.dueDateText,
                        onValueChange = { viewModel.onAction(UpdateReminderAction.UpdateDueDate(it)) },
                        label = { Text(stringResource(R.string.due_date_time_format)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(AppDimensions.dp16),
                        colors = softFieldColors(),
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = stringResource(R.string.due_date_time_format)
                                )
                            }
                        }
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.dp12)) {
                    FormSectionLabel(stringResource(R.string.category_section))
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = state.selectedCategory?.name ?: stringResource(R.string.none),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.category)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            shape = RoundedCornerShape(AppDimensions.dp16),
                            colors = softFieldColors(),
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.none)) },
                                onClick = {
                                    viewModel.onAction(UpdateReminderAction.SelectCategory(null))
                                    categoryExpanded = false
                                }
                            )
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        viewModel.onAction(UpdateReminderAction.SelectCategory(category))
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.dp12)) {
                    FormSectionLabel(stringResource(R.string.repeat_section))
                    val hasDate = state.dueDateText.isNotBlank()
                    ExposedDropdownMenuBox(
                        expanded = recurrenceExpanded && hasDate,
                        onExpandedChange = { if (hasDate) recurrenceExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = state.selectedRecurrence,
                            onValueChange = {},
                            readOnly = true,
                            enabled = hasDate,
                            label = { Text(stringResource(R.string.recurrence_label)) },
                            supportingText = {
                                if (!hasDate) Text(stringResource(R.string.choose_due_date_for_recurrence))
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(recurrenceExpanded) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            shape = RoundedCornerShape(AppDimensions.dp16),
                            colors = softFieldColors()
                        )
                        if (hasDate) {
                            ExposedDropdownMenu(
                                expanded = recurrenceExpanded,
                                onDismissRequest = { recurrenceExpanded = false }
                            ) {
                                RecurrenceType.entries.forEach { recurrence ->
                                    DropdownMenuItem(
                                        text = { Text(recurrence.name) },
                                        onClick = {
                                            viewModel.onAction(UpdateReminderAction.SelectRecurrence(recurrence.name))
                                            recurrenceExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.dp12)) {
                    FormSectionLabel(stringResource(R.string.priority_label).uppercase())
                    if (priorities.isNotEmpty()) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            priorities.forEachIndexed { index, priority ->
                                SegmentedButton(
                                    selected = state.selectedPriority == priority,
                                    onClick = { viewModel.onAction(UpdateReminderAction.SelectPriority(priority)) },
                                    shape = SegmentedButtonDefaults.itemShape(index, priorities.size)
                                ) {
                                    Text(priority.name)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        showTitleError = state.title.isBlank()
                        showDescriptionError = state.description.isBlank()
                        if (!showTitleError && !showDescriptionError) {
                            viewModel.onAction(UpdateReminderAction.Submit)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(AppDimensions.dp54),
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
                        Text(stringResource(R.string.update_reminder_button), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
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
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.select_time)) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    val date = pickedDate.ifBlank { state.dueDateText.substringBefore('T') }
                    val time = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
                    if (date.isNotBlank()) {
                        viewModel.onAction(UpdateReminderAction.UpdateDueDate("$date" + "T" + time))
                    }
                    showTimePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@Composable
private fun FormSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun FormError(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}

@Composable
private fun softFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha12Percent),
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha12Percent)
)
