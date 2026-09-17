package com.example.myfirstkmp.views

import androidx.compose.foundation.border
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
import com.example.myfirstkmp.helpers.EnumConverter
import com.example.myfirstkmp.R
import com.example.myfirstkmp.viewModels.AuthViewModel
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.views.theme.AppDimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RemindersViewModel,
    authViewModel: AuthViewModel? = null,
    navController: NavController,
) {
    val reminders by viewModel.reminders.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(R.string.home_page_title)) },
                actions = {
                    var expanded by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                    ) {
                        IconButton(onClick = { expanded = !expanded }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Sign Out") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Person,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    if (authViewModel != null) {
                                        authViewModel.signOut()
                                        navController.navigate("login") {
                                            popUpTo("home") { inclusive = true }

                                        }
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (isDarkMode) "Light Mode"
                                        else "Dark Mode"
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.DarkMode,
                                        contentDescription = null
                                    )
                                },
                                onClick = { viewModel.toggleDarkMode() }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("addReminder") },
                shape = CircleShape
            ) {
                Text(stringResource(R.string.add_button))
            }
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
                items(reminders, key = { it.id }) { reminder ->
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
                            .padding(
                                horizontal = AppDimensions.paddingExtraSmall,
                                vertical = AppDimensions.paddingSmall
                            ),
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
                                "Priority: ${EnumConverter.getReminderPriority(reminder.priorityId)}",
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
                                .size(AppDimensions.buttonSize)
                                .padding(AppDimensions.paddingExtraSmall)
                                .border(
                                    AppDimensions.borderThin,
                                    MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                        ) {
                            Text(
                                stringResource(R.string.update),
                                fontSize = AppDimensions.fontSizeSmall
                            )
                        }
                        TextButton(
                            onClick = { viewModel.deleteReminder(reminder) }, modifier = Modifier
                                .size(AppDimensions.buttonSize)
                                .padding(AppDimensions.paddingExtraSmall)
                                .border(
                                    AppDimensions.borderThin,
                                    MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                        ) {
                            Text(
                                stringResource(R.string.delete),
                                fontSize = AppDimensions.fontSizeSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
