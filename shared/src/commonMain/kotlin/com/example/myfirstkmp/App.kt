package com.example.myfirstkmp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

    val isDarkMode by homeViewModel.isDarkMode.collectAsState()

    val colorScheme = if (isDarkMode) {
        darkColorScheme(
            primary = Color(0xFFBB86FC),
            secondary = Color(0xFF03DAC6),
            tertiary = Color(0xFF03DAC6)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF6200EE),
            secondary = Color(0xFF03DAC6),
            tertiary = Color(0xFF1F1F1F)
        )
    }

    val navController = rememberNavController()
    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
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
                    val id =
                        backStackEntry.savedStateHandle.get<Long>("reminderId") ?: return@composable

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
}