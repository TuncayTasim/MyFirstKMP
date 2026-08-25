package com.example.myfirstkmp.views

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myfirstkmp.helpers.EnumConverter
import com.example.myfirstkmp.viewModels.RemindersViewModel

@Composable
fun HomeScreen(
    viewModel: RemindersViewModel,
    navController: NavController,
) {
    val reminders by viewModel.reminders.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Reminders")
                Button(onClick = { viewModel.toggleDarkMode() }) {
                    Text(if (isDarkMode) "☀️" else "🌙")
                }
            }


            Spacer(modifier = Modifier.height(18.dp))

            TextField(
                value = searchQuery,
                onValueChange = { newQuery ->
                    viewModel.updateSearchQuery(newQuery)
                },
                label = { Text("Search reminders...") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.updateSearchQuery("")
                        }) {
                            Text("✕")
                        }
                    }
                }
            )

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
                            onCheckedChange = { viewModel.toggleDone(reminder) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reminder.title)
                            if (reminder.description.isNotBlank()) {
                                Text(
                                    reminder.description,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                "Priority: " + reminder.priority.name,
                                style = MaterialTheme.typography.bodySmall
                            )
                            reminder.dueDate?.let { date ->
                                Text("Due: $date", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "Category: ${EnumConverter.getReminderCategory(reminder.categoryId)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        TextButton(
                            onClick = { navController.navigate("updateReminder/${reminder.id}") },
                            modifier = Modifier
                                .size(70.dp)
                                .padding(4.dp)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                        ) {
                            Text("Update", fontSize = 10.sp)
                        }
                        TextButton(
                            onClick = { viewModel.deleteReminder(reminder) }, modifier = Modifier
                                .size(70.dp)
                                .padding(4.dp)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                        ) {
                            Text("Delete", fontSize = 10.sp)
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
}

@Preview
@Composable
private fun HomeScreenPreview() {
}