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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.myfirstkmp.viewModels.UpdateReminderViewModel
import com.example.myfirstkmp.data.enums.ReminderPriority

@Composable
fun UpdateReminderScreen(
    viewModel: UpdateReminderViewModel,
    navController: NavController,
) {
    val newTitle by viewModel.title.collectAsState()
    val newDescription by viewModel.description.collectAsState()
    val newDueDateText by viewModel.dueDateText.collectAsState()
    val newPriority by viewModel.priority.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val success by viewModel.updateSuccess.collectAsState()  // ← ADDED

    LaunchedEffect(success) {
        if (success) {
            viewModel.resetSuccessState()
            navController.popBackStack()
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        TopAppBar(
            title = {
                Text("Update Reminder")
            },
            navigationIcon = {
                    IconButton(onClick =  navController::popBackStack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            Text("Priority: ")
            ReminderPriority.entries.forEach { priority ->
                Button(
                    onClick = { viewModel.onPriorityChange(priority) },
                    modifier = Modifier.padding(4.dp),
                    enabled = newPriority != priority
                ) {
                    Text(priority.name)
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

@Preview
@Composable
private fun UpdateReminderScreenPreview() {
    val navController = rememberNavController()
}