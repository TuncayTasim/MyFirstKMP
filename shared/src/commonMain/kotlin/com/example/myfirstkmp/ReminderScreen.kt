package com.example.myfirstkmp

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstkmp.data.Reminder

@Composable
fun ReminderScreen(
    reminders: List<Reminder>,
    newTitle: String,
    newDescription: String,
    newDueDateText: String,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDueDateTextChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onToggle: (Reminder) -> Unit,
    onDelete: (Reminder) -> Unit,
) {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(32.dp)
        ) {
            TextField(
                value = newTitle,
                onValueChange = onTitleChange,
                label = { Text("New reminder") },
                modifier = Modifier.fillMaxWidth().padding(8.dp).border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
            )
            TextField(
                value = newDescription,
                onValueChange = onDescriptionChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth().padding(8.dp).border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large
            )
            TextField(
                value = newDueDateText,
                onValueChange = onDueDateTextChange,
                label = { Text("Due date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth().padding(8.dp).border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large
            )


            Spacer(modifier = Modifier.height(32.dp))

            LazyColumn {
                items(reminders, key = { it.id }) { reminder ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = reminder.isDone,
                            onCheckedChange = { onToggle(reminder) },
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
                        TextButton(onClick = { onDelete(reminder) }) {
                            Text("Delete")
                        }
                    }
                }
            }

            FloatingActionButton(
                    onClick = onAddClick,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.End).padding(vertical = 16.dp)
            ) {
            Text("+")
        }
        }
    }
}

// ---- Live preview, with fake in-memory data — no database, no emulator needed ----
@Preview
@Composable
private fun ReminderScreenPreview() {
    ReminderScreen(
        reminders = listOf(
            Reminder(id = 1, title = "Buy milk", description = "2% please", isDone = false),
            Reminder(id = 2, title = "Pay rent", description = "", isDone = true),
        ),
        newTitle = "",
        newDescription = "",
        newDueDateText = "",
        onTitleChange = {},
        onDescriptionChange = {},
        onDueDateTextChange = {},
        onAddClick = {},
        onToggle = {},
        onDelete = {},
    )
}