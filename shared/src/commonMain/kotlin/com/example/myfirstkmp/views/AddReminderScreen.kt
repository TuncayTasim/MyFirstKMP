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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstkmp.data.enums.ReminderCategory
import com.example.myfirstkmp.data.enums.ReminderPriority
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.myfirstkmp.helpers.EnumConverter

@Composable
fun AddReminderScreen(
    viewModel: AddReminderViewModel,
    navController: NavController,
) {
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val dueDateText by viewModel.dueDateText.collectAsState()
    val priority by viewModel.priority.collectAsState()
    val category by viewModel.category.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val success by viewModel.addReminderSuccess.collectAsState()

    var categoryExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(success) {
        if (success) {
            viewModel.resetSuccessState()
            navController.popBackStack()
        }
    }
    Scaffold{ paddingValues ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = paddingValues.calculateTopPadding())
        ) {
            TopAppBar(
                title = { Text("Add Reminder") },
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
                value = title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("New reminder") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !isLoading
            )
            TextField(
                value = description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !isLoading
            )
            TextField(
                value = dueDateText,
                onValueChange = viewModel::onDueDateChange,
                label = { Text("Due date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                enabled = !isLoading
            )
            Row {
                Text("Category:")
                Button(
                    onClick = { categoryExpanded = true },
                    modifier = Modifier.padding(8.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Choose category: ${EnumConverter.getReminderCategory(category)}")
                }

                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    ReminderCategory.entries.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.name) },
                            onClick = {
                                viewModel.onCategoryChange(c.ordinal.toLong() + 2)
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
            Row {
                Text("Priority: ")
                Button(
                    onClick = { priorityExpanded = true },
                    modifier = Modifier.padding(8.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Choose priority: ${priority.name}")
                }
                DropdownMenu(
                    expanded = priorityExpanded,
                    onDismissRequest = { priorityExpanded = false }
                ) {
                    ReminderPriority.entries.forEach { p ->
                        DropdownMenuItem(
                            text = { Text(p.name) },
                            onClick = {
                                viewModel.onPriorityChange(p)
                                priorityExpanded = false
                            }
                        )
                    }
                }
            }
            Button(
                onClick = viewModel::addReminder,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Add Reminder")
                }
            }
        }
    }
}

@Preview
@Composable
private fun AddReminderScreenPreview() {
}