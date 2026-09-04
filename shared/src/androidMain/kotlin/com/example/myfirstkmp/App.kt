package com.example.myfirstkmp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfirstkmp.viewModels.AddReminderViewModel
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.viewModels.UpdateReminderViewModel
import com.example.myfirstkmp.data.ReminderDatabase
import com.example.myfirstkmp.di.RemindersModule
import com.example.myfirstkmp.views.AddReminderScreen
import com.example.myfirstkmp.views.HomeScreen
import com.example.myfirstkmp.views.UpdateReminderScreen
import com.example.myfirstkmp.views.theme.darkColorScheme
import com.example.myfirstkmp.views.theme.lightColorScheme
import org.koin.compose.koinInject
import org.koin.core.context.GlobalContext
import org.koin.core.context.GlobalContext.startKoin
@Composable
fun App(database: ReminderDatabase) {
    if (GlobalContext.getOrNull() == null) {
        startKoin {
            modules(RemindersModule(database))
        }
    }

    val homeViewModel: RemindersViewModel = koinInject()
    val addReminderViewModel: AddReminderViewModel = koinInject()
    val updateReminderViewModel: UpdateReminderViewModel = koinInject()

    val isDarkMode by homeViewModel.isDarkMode.collectAsState()

    val colorScheme = if (isDarkMode) {
        darkColorScheme
    } else {
        lightColorScheme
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