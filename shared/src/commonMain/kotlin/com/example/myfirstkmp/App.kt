package com.example.myfirstkmp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myfirstkmp.data.ReminderDao
import kotlinx.datetime.LocalDate

@Composable
fun App(reminderDao: ReminderDao) {
    // remember { } keeps this ViewModel instance alive across recompositions
    // (i.e. it won't be recreated every time the UI redraws).
    val viewModel = remember { RemindersViewModel(reminderDao) }

    // "by" here delegates the property read to the StateFlow's current value.
    // Whenever `reminders` emits a new list, this line triggers a recomposition (UI refresh).
    val reminders by viewModel.reminders.collectAsState()

    var newTitle by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newDueDateText by remember { mutableStateOf("") }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("New reminder") },
                    modifier = Modifier.fillMaxWidth(0.7f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    val parsedDate = newDueDateText.trim().takeIf { it.isNotEmpty() }?.let { text ->
                        runCatching { LocalDate.parse(text) }.getOrNull()
                    }
                    viewModel.addReminder(newTitle, newDescription, parsedDate)
                    newTitle = ""
                    newDescription = ""
                    newDueDateText = ""
                }) {
                    Text("Add")
                }
                TextField(
                    value = newDescription,
                    onValueChange = { newDescription = it },
                    label = { Text("Description") },
                )
                TextField(
                    value = newDueDateText,
                    onValueChange = { newDueDateText = it },
                    label = { Text("Due date (YYYY-MM-DD, optional)") },
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(reminders, key = { it.id }) { reminder ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = reminder.isDone,
                            onCheckedChange = { viewModel.toggleDone(reminder) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reminder.title)
                            if (reminder.description.isNotBlank()) {
                                Text(reminder.description, style = MaterialTheme.typography.bodySmall)
                            }
                            reminder.dueDate?.let { date ->
                                Text("Due: $date", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        TextButton(onClick = { viewModel.deleteReminder(reminder) }) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}