package com.example.myfirstkmp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfirstkmp.viewModels.AddReminderViewModel
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.viewModels.UpdateReminderViewModel
import com.example.myfirstkmp.data.ReminderDatabase
import com.example.myfirstkmp.views.AddReminderScreen
import com.example.myfirstkmp.views.HomeScreen
import com.example.myfirstkmp.views.UpdateReminderScreen

@Composable
fun App(database: ReminderDatabase) {
    val addReminderViewModel = remember { AddReminderViewModel(database.reminderDao()) }
    val updateReminderViewModel = remember { UpdateReminderViewModel(database.reminderDao()) }
    val homeViewModel = remember { RemindersViewModel(database.reminderDao()) }

    val navController = rememberNavController()
    MaterialTheme {
        NavHost(navController = navController, startDestination = "home") {
            composable(route = "home") {
                HomeScreen(
                    viewModel = homeViewModel,
                    navController = navController,
                )
            }
            composable(route = "addReminder") {
                AddReminderScreen(
                    viewModel = addReminderViewModel,
                    navController = navController,
                )
            }
            composable(
                route = "updateReminder/{reminderId}",
                arguments = listOf(navArgument("reminderId") { type = NavType.LongType })
            ) { backStackEntry ->
                val id = backStackEntry.savedStateHandle.get<Long>("reminderId") ?: return@composable

                LaunchedEffect(id) {
                    updateReminderViewModel.loadReminder(id)
                }

                UpdateReminderScreen(
                    viewModel = updateReminderViewModel,
                    navController = navController,
                )
            }
        }
    }
}