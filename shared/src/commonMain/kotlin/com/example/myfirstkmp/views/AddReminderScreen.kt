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
import androidx.navigation.compose.rememberNavController
import com.example.myfirstkmp.data.enums.ReminderPriority

@Composable
fun AddReminderScreen(
    viewModel: AddReminderViewModel,
    navController: NavController,
) {
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val dueDateText by viewModel.dueDateText.collectAsState()
    val priority by viewModel.priority.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val success by viewModel.addReminderSuccess.collectAsState()

    LaunchedEffect(success) {
        if (success) {
            viewModel.resetSuccessState()
            navController.popBackStack()
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        TopAppBar(
            title = { Text("Add Reminder") },
            navigationIcon = {
                IconButton(onClick = navController::popBackStack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            Text("Priority: ")
            ReminderPriority.entries.forEach { p ->
                Button(
                    onClick = { viewModel.onPriorityChange(p) },
                    modifier = Modifier.padding(4.dp),
                    enabled = priority != p && !isLoading
                ) {
                    Text(p.name)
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

@Preview
@Composable
private fun AddReminderScreenPreview() {
    val navController = rememberNavController()
}