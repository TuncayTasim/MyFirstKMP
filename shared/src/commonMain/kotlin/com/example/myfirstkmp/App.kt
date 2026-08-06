package com.example.myfirstkmp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfirstkmp.ViewModels.AddReminderViewModel
import com.example.myfirstkmp.ViewModels.RemindersViewModel
import com.example.myfirstkmp.ViewModels.UpdateReminderViewModel
import com.example.myfirstkmp.data.ReminderDatabase
import com.example.myfirstkmp.data.enums.ReminderPriority
import com.example.myfirstkmp.features.AddReminderScreen
import com.example.myfirstkmp.features.HomeScreen
import com.example.myfirstkmp.features.UpdateReminderScreen

@Composable
fun App(database: ReminderDatabase) {
    val addReminderViewModel = remember { AddReminderViewModel(database.reminderDao()) }
    val updateReminderViewModel = remember { UpdateReminderViewModel(database.reminderDao()) }

    val homeViewModel = remember { RemindersViewModel(database.reminderDao()) }
    val reminders by homeViewModel.reminders.collectAsState()

    val navController = rememberNavController()
    MaterialTheme {
        NavHost(navController = navController, startDestination = "home") {
            composable(route = "home") {
                HomeScreen(
                    reminders = reminders,
                    navController = navController,
                    onToggle = { reminder -> homeViewModel.toggleDone(reminder) },
                    onDelete = { reminder -> homeViewModel.deleteReminder(reminder) },
                )
            }
            composable(route = "addReminder") {

                var newTitle by remember { mutableStateOf("") }
                var newDescription by remember { mutableStateOf("") }
                var newDueDateText by remember { mutableStateOf("") }
                var newPriority by remember { mutableStateOf(ReminderPriority.LOW) }

                AddReminderScreen(
                    navController = navController,
                    newTitle = newTitle,
                    newDescription = newDescription,
                    newDueDateText = newDueDateText,
                    newPriority = newPriority,
                    onTitleChange = { newTitle = it },
                    onDescriptionChange = { newDescription = it },
                    onDueDateTextChange = { newDueDateText = it },
                    onPriorityChange = { newPriority = it },
                    onAddReminder = { title, description, dueDate, priority ->
                        addReminderViewModel.addReminder(title, description, dueDate, priority)
                    }
                )
            }
            composable(
                route = "updateReminder/{reminderId}",
                arguments = listOf(navArgument("reminderId") { type = NavType.LongType })
            ) {
                backStackEntry ->
                val id = backStackEntry.savedStateHandle.get<Long>("reminderId") ?: return@composable
                var newTitle by remember { mutableStateOf("") }
                var newDescription by remember { mutableStateOf("") }
                var newDueDateText by remember { mutableStateOf("") }
                var newPriority by remember { mutableStateOf(ReminderPriority.LOW) }

                LaunchedEffect(id) {
                    val reminder = updateReminderViewModel.loadReminder(id)
                    reminder?.let {
                        newTitle = it.title
                        newDescription = it.description
                        newDueDateText = it.dueDate?.toString() ?: ""
                        newPriority = it.priority
                    }
                }

                UpdateReminderScreen(
                    navController = navController,
                    id = id,
                    newTitle = newTitle,
                    newDescription = newDescription,
                    newDueDateText = newDueDateText,
                    newPriority = newPriority,
                    onTitleChange = { newTitle = it },
                    onDescriptionChange = { newDescription = it },
                    onDueDateTextChange = { newDueDateText = it },
                    onPriorityChange = { newPriority = it },
                    onUpdateReminder = { id, title, description, dueDate, priority ->
                        updateReminderViewModel.updateReminder(id, title, description, dueDate, priority)
                    }
                )
            }
        }
    }
}