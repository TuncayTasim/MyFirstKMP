package com.example.myfirstkmp.features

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.myfirstkmp.data.models.Reminder

@Composable
fun HomeScreen(
    reminders: List<Reminder>,
    navController: NavController,
    onToggle: (Reminder) -> Unit,
    onDelete: (Reminder) -> Unit,
) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(16.dp)
        ) {

            Spacer(modifier = Modifier.height(18.dp))

            LazyColumn {
                items(reminders, key = { it.id }) { reminder ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .border(2.dp, MaterialTheme.colorScheme.primary, shape = CircleShape)
                            .padding(horizontal = 4.dp, vertical = 8.dp),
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
                            Text("Priority: "+ reminder.priority.name, style = MaterialTheme.typography.bodySmall)
                            reminder.dueDate?.let { date ->
                                Text("Due: $date", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        TextButton(onClick = { navController.navigate("updateReminder/${reminder.id}") }, modifier = Modifier
                            .padding(4.dp)
                            .border(1.dp, MaterialTheme.colorScheme.primary, shape = CircleShape)) {
                            Text("Update")
                        }
                        TextButton(onClick = { onDelete(reminder) }, modifier = Modifier
                            .padding(4.dp)
                            .border(1.dp, MaterialTheme.colorScheme.primary, shape = CircleShape)){
                            Text("Delete")
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { navController.navigate("addReminder") },
                shape = CircleShape,
                modifier = Modifier.align(Alignment.End).padding(vertical = 16.dp)
            ) {
                Text("+")
            }
        }
}

// ---- Live preview, with fake in-memory data — no database, no emulator needed ----
@Preview
@Composable
private fun HomeScreenPreview() {
    val navController = rememberNavController()
    HomeScreen(
        reminders = listOf(
            Reminder(id = 1, title = "Buy milk", description = "2% please", isDone = false),
            Reminder(id = 2, title = "Pay rent", description = "", isDone = true),
        ),
        navController = navController,
        onToggle = {},
        onDelete = {}
    )
}