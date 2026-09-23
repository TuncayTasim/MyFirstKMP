package com.example.myfirstkmp.views

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myfirstkmp.R
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.viewModels.AuthViewModel
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.views.theme.AppDimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RemindersViewModel,
    navController: NavController,
) {
    val reminders by viewModel.detailedReminders.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var reminderToDelete by remember{mutableStateOf<Reminder?>(null)}

    reminderToDelete?.let { reminder ->
        AlertDialog(
            onDismissRequest = { reminderToDelete = null }, // Closes dialog on outside tap
            title = { Text("Delete Reminder") },
            text = { Text("Are you sure you want to delete '${reminder.title}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteReminder(reminder)
                        reminderToDelete = null // Hide dialog after deleting
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { reminderToDelete = null } // Hide dialog on cancel
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(R.string.home_page_title)) },
            )
        },
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    Button(
                        onClick = { navController.navigate("archive") },
                        modifier = Modifier.padding(AppDimensions.paddingSmall).weight(1f)
                    ) { Text("Archive")}
                    Button(
                        onClick = { navController.navigate("settings") },
                        modifier = Modifier.padding(AppDimensions.paddingSmall).weight(1f)
                    ) { Text("Settings")}
                    FloatingActionButton(
                        onClick = { navController.navigate("addReminder") },
                        shape = CircleShape,
                        modifier = Modifier.padding(AppDimensions.paddingSmall)
                    ) {
                        Text(stringResource(R.string.add_button))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(top = paddingValues.calculateTopPadding())
        ) {
            Spacer(modifier = Modifier.height(AppDimensions.spacerHeight))

            TextField(
                value = searchQuery,
                onValueChange = { newQuery ->
                    viewModel.updateSearchQuery(newQuery)
                },
                label = { Text(text = stringResource(R.string.search_reminders)) },
                modifier = Modifier
                    .padding(AppDimensions.paddingSmall)
                    .fillMaxWidth(),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.updateSearchQuery("")
                        }) {
                            Text(stringResource(R.string.clear_search))
                        }
                    }
                }
            )

            LazyColumn {
                items(reminders, key = { it.reminder.id }) { reminder ->
                    Row(
                        modifier = Modifier
                            .padding(AppDimensions.paddingSmall)
                            .fillMaxWidth()
                            .padding(vertical = AppDimensions.paddingMedium)
                            .border(
                                AppDimensions.borderMedium,
                                MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                            .combinedClickable(
                                onClick = { navController.navigate("updateReminder/${reminder.reminder.id}")},
                                onLongClick = { reminderToDelete = reminder.reminder }
                            )
                            .padding(
                                horizontal = AppDimensions.paddingExtraSmall,
                                vertical = AppDimensions.paddingSmall
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = reminder.reminder.isDone,
                            onCheckedChange = { viewModel.toggleDone(reminder.reminder) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reminder.reminder.title)
                            if (reminder.reminder.description.isNotBlank()) {
                                Text(
                                    reminder.reminder.description,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                "Priority: ${reminder.priority?.name}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            reminder.reminder.dueDate?.let { date ->
                                Text("Due: $date", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "Category: ${reminder.category?.name}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
