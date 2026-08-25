package com.example.myfirstkmp.views

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myfirstkmp.data.enums.ReminderCategory
import com.example.myfirstkmp.viewModels.UpdateReminderViewModel
import com.example.myfirstkmp.data.enums.ReminderPriority
import com.example.myfirstkmp.helpers.EnumConverter

@Composable
fun UpdateReminderScreen(
    viewModel: UpdateReminderViewModel,
    navController: NavController,
) {
    val newTitle by viewModel.title.collectAsState()
    val newDescription by viewModel.description.collectAsState()
    val newDueDateText by viewModel.dueDateText.collectAsState()
    val newPriority by viewModel.priority.collectAsState()
    val newCategory by viewModel.category.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val success by viewModel.updateSuccess.collectAsState()

    var categoryExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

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
                    Text("Update Reminder")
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
                label = { Text("Update reminder") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
            )
            TextField(
                value = newDescription,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large
            )
            TextField(
                value = newDueDateText,
                onValueChange = viewModel::onDueDateChange,
                label = { Text("Due date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large
            )
            Row {
                Text("Category:")
                Button(
                    onClick = { categoryExpanded = true },
                    modifier = Modifier.padding(8.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Update category: ${EnumConverter.getReminderCategory(newCategory)}")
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
                    Text("Update priority: ${newPriority.name}")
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
                onClick = viewModel::updateReminder,  // ← CHANGED: was onUpdateReminder()
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                enabled = !isLoading  // ← ADDED
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Update Reminder")
                }
            }
        }
    }
}

@Preview
@Composable
private fun UpdateReminderScreenPreview() {
}