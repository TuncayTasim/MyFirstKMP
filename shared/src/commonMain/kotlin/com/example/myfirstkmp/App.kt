package com.example.myfirstkmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.myfirstkmp.data.ReminderDatabase
import kotlinx.datetime.LocalDate

@Composable
fun App(database: ReminderDatabase) {
    val viewModel = remember { RemindersViewModel(database) }
    val reminders by viewModel.reminders.collectAsState()

    var newTitle by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newDueDateText by remember { mutableStateOf("") }

    ReminderScreen(
        reminders = reminders,
        newTitle = newTitle,
        newDescription = newDescription,
        newDueDateText = newDueDateText,
        onTitleChange = { newTitle = it },
        onDescriptionChange = { newDescription = it },
        onDueDateTextChange = { newDueDateText = it },
        onAddClick = {
            val parsedDate = newDueDateText.trim().takeIf { it.isNotEmpty() }?.let { text ->
                runCatching { LocalDate.parse(text) }.getOrNull()
            }
            viewModel.addReminder(newTitle, newDescription, parsedDate)
            newTitle = ""
            newDescription = ""
            newDueDateText = ""
        },
        onToggle = { reminder -> viewModel.toggleDone(reminder) },
        onDelete = { reminder -> viewModel.deleteReminder(reminder) },
    )
}