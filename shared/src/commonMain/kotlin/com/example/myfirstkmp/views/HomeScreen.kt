package com.example.myfirstkmp.views

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.CenterAlignedTopAppBar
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
import org.jetbrains.compose.resources.stringResource
import androidx.navigation.NavController
import com.example.myfirstkmp.helpers.EnumConverter
import com.example.myfirstkmp.viewModels.RemindersViewModel
import myfirstkmp.shared.generated.resources.Res
import myfirstkmp.shared.generated.resources.home_page_title
import myfirstkmp.shared.generated.resources.search_reminders
import myfirstkmp.shared.generated.resources.light_mode_icon
import myfirstkmp.shared.generated.resources.dark_mode_icon
import myfirstkmp.shared.generated.resources.clear_search
import myfirstkmp.shared.generated.resources.update
import myfirstkmp.shared.generated.resources.delete
import myfirstkmp.shared.generated.resources.add_button
import com.example.myfirstkmp.views.theme.AppDimensions

@Composable
fun HomeScreen(
    viewModel: RemindersViewModel,
    navController: NavController,
) {
    val reminders by viewModel.reminders.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(Res.string.home_page_title)) },
                actions = {
                    Box(modifier = Modifier.clickable { viewModel.toggleDarkMode() }.padding(AppDimensions.paddingLarge)) {
                        Text(if (isDarkMode) stringResource(Res.string.light_mode_icon) else stringResource(Res.string.dark_mode_icon))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
        ) {
            Spacer(modifier = Modifier.height(AppDimensions.spacerHeight))

            TextField(
                value = searchQuery,
                onValueChange = { newQuery ->
                    viewModel.updateSearchQuery(newQuery)
                },
                label = { Text(text = stringResource(Res.string.search_reminders)) },
                modifier = Modifier.padding(AppDimensions.paddingSmall).fillMaxWidth(),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.updateSearchQuery("")
                        }) {
                            Text(stringResource(Res.string.clear_search))
                        }
                    }
                }
            )

            LazyColumn {
                items(reminders, key = { it.id }) { reminder ->
                    Row(
                        modifier = Modifier.padding(AppDimensions.paddingSmall).fillMaxWidth()
                            .padding(vertical = AppDimensions.paddingMedium)
                            .border(AppDimensions.borderMedium, MaterialTheme.colorScheme.primary, shape = CircleShape)
                            .padding(horizontal = AppDimensions.paddingExtraSmall, vertical = AppDimensions.paddingSmall),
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
                            Text(stringResource(Res.string.update), fontSize = AppDimensions.fontSizeSmall)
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
                            Text(stringResource(Res.string.delete), fontSize = AppDimensions.fontSizeSmall)
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { navController.navigate("addReminder") },
                shape = CircleShape,
                modifier = Modifier.padding(AppDimensions.paddingSmall).align(Alignment.End)
            ) {
                Text(stringResource(Res.string.add_button))
            }
        }
    }
}