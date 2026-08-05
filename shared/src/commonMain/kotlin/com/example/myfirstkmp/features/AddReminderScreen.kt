package com.example.myfirstkmp.features

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.datetime.LocalDate

@Composable
fun AddReminderScreen(
    navController: NavController,
    newTitle: String,
    newDescription: String,
    newDueDateText: String,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDueDateTextChange: (String) -> Unit,
    onAddReminder: (title: String, description: String, dueDate: LocalDate?) -> Unit
) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            TextField(
                value = newTitle,
                onValueChange = onTitleChange,
                label = { Text("New reminder") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
            )
            TextField(
                value = newDescription,
                onValueChange = onDescriptionChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large
            )
            TextField(
                value = newDueDateText,
                onValueChange = onDueDateTextChange,
                label = { Text("Due date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large
            )
            Button(
                onClick = {
                    val parsedDate =
                        newDueDateText.trim().takeIf { it.isNotEmpty() }?.let { text ->
                            runCatching { LocalDate.parse(text) }.getOrNull()
                        }
                    onAddReminder(newTitle, newDescription, parsedDate)
                    navController.popBackStack()  // Go back to home
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text("Add Reminder")
            }
        }
}

// ---- Live preview, with fake in-memory data — no database, no emulator needed ----
@Preview
@Composable
private fun AddReminderScreenPreview() {
    val navController = rememberNavController()
    AddReminderScreen(
        navController = navController,
        newTitle = "",
        newDescription = "",
        newDueDateText = "",
        onTitleChange = {},
        onDescriptionChange = {},
        onDueDateTextChange = {},
        onAddReminder = { _, _, _ -> }
    )
}