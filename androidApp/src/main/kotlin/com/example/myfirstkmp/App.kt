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
import com.example.myfirstkmp.data.ReminderDatabase
import com.example.myfirstkmp.di.AuthModule
import com.example.myfirstkmp.di.RemindersModule
import com.example.myfirstkmp.viewModels.AddReminderViewModel
import com.example.myfirstkmp.viewModels.AuthViewModel
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.viewModels.UpdateReminderViewModel
import com.example.myfirstkmp.views.AddReminderScreen
import com.example.myfirstkmp.views.ArchiveScreen
import com.example.myfirstkmp.views.HomeScreen
import com.example.myfirstkmp.views.LoginScreen
import com.example.myfirstkmp.views.SettingsScreen
import com.example.myfirstkmp.views.UpdateReminderScreen
import com.example.myfirstkmp.views.theme.AppDimensions
import com.example.myfirstkmp.views.theme.LocalAppDimensions
import com.example.myfirstkmp.views.theme.darkColorScheme
import com.example.myfirstkmp.views.theme.lightColorScheme
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.context.GlobalContext
import org.koin.core.context.GlobalContext.startKoin
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import com.example.myfirstkmp.di.platformModule
import com.example.myfirstkmp.viewModels.UpdateReminderAction
import org.koin.dsl.module
@Composable
fun App(database: ReminderDatabase) {
    val context = LocalContext.current
    if (GlobalContext.getOrNull() == null) {
        startKoin {
            val contextModule = module {
                single<Context> { context.applicationContext }
            }
            modules(RemindersModule(database), AuthModule, platformModule, contextModule)
        }
    }

    val homeViewModel: RemindersViewModel = koinViewModel()
    val addReminderViewModel: AddReminderViewModel = koinViewModel()
    val updateReminderViewModel: UpdateReminderViewModel = koinViewModel()
    val authViewModel: AuthViewModel = koinViewModel()

    val isDarkMode by homeViewModel.isDarkMode.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val colorScheme = if (isDarkMode) {
        darkColorScheme
    } else {
        lightColorScheme
    }

    val startDestination = if (currentUser != null) "home" else "login"

    val navController = rememberNavController()
    CompositionLocalProvider(LocalAppDimensions provides AppDimensions) {
        MaterialTheme(colorScheme = colorScheme) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
            NavHost(navController = navController, startDestination = startDestination) {
                composable(route = "login") {
                    LoginScreen(
                        authViewModel = authViewModel,
                        navController = navController
                    )
                }
                composable(route = "home") {
                    HomeScreen(
                        viewModel = homeViewModel,
                        navController = navController
                    )
                }
                composable(route = "archive") {
                    ArchiveScreen(
                        viewModel = homeViewModel,
                        navController = navController
                    )
                }
                composable(route = "settings") {
                    SettingsScreen(
                        viewModel = homeViewModel,
                        navController = navController,
                        authViewModel = authViewModel
                    )
                }
                composable(route = "addReminder") {
                    AddReminderScreen(
                        viewModel = addReminderViewModel,
                        navController = navController
                    )
                }
                composable(
                    route = "updateReminder/{reminderId}",
                    arguments = listOf(navArgument("reminderId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val id =
                        backStackEntry.savedStateHandle.get<Long>("reminderId") ?: return@composable

                    LaunchedEffect(id) {
                        updateReminderViewModel.onAction(UpdateReminderAction.LoadReminder(id))
                    }

                    UpdateReminderScreen(
                        viewModel = updateReminderViewModel,
                        navController = navController
                    )
                }
                }
            }
        }
    }
}
