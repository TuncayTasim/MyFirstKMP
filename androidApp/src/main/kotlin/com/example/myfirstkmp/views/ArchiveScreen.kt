package com.example.myfirstkmp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.example.myfirstkmp.views.constants.AppDimensions
import com.example.myfirstkmp.views.constants.AppOpacity
import com.example.myfirstkmp.R
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.viewModels.RemindersAction
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.views.constants.NavigationRoutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveScreen(
    viewModel: RemindersViewModel,
    navController: NavController,
) {
    val reminders by viewModel.archivedReminders.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var reminderToDelete by remember { mutableStateOf<Reminder?>(null) }
    val haptic = LocalHapticFeedback.current

    reminderToDelete?.let { reminder ->
        AlertDialog(
            onDismissRequest = { reminderToDelete = null },
            title = { Text(stringResource(R.string.delete_reminder_title)) },
            text = { Text(stringResource(R.string.delete_reminder_confirmation, reminder.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onAction(RemindersAction.DeleteReminder(reminder))
                        reminderToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { reminderToDelete = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.archive_page_title)) },
                navigationIcon = {
                    IconButton(onClick = navController::popBackStack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(insets),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = AppDimensions.dp20,
                end = AppDimensions.dp20,
                top = AppDimensions.dp14,
                bottom = AppDimensions.dp24
            ),
            verticalArrangement = Arrangement.spacedBy(AppDimensions.dp14)
        ) {
            item {
                Column {
                    Text(
                        text = stringResource(R.string.archive_description),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onAction(RemindersAction.UpdateSearchQuery(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(AppDimensions.dp16),
                    placeholder = { Text(stringResource(R.string.search_reminders)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onAction(RemindersAction.UpdateSearchQuery("")) }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear_search))
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha12Percent),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha12Percent),
                        focusedBorderColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha58Percent),
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha58Percent)
                    )
                )
            }

            if (reminders.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.archived_reminders),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (reminders.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(top = AppDimensions.dp10),
                        shape = RoundedCornerShape(AppDimensions.dp22),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha12Percent)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = AppDimensions.dp24, vertical = AppDimensions.dp32),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (searchQuery.isBlank()) stringResource(R.string.nothing_completed) else stringResource(R.string.no_matches_found),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (searchQuery.isBlank()) {
                                    stringResource(R.string.completed_reminders_empty)
                                } else {
                                    stringResource(R.string.try_different_title)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = AppDimensions.dp6)
                            )
                        }
                    }
                }
            }

            items(reminders, key = { it.reminder.id }) { item ->
                val reminder = item.reminder
                ReminderListCard(
                    reminder = reminder,
                    priorityName = item.priority?.name,
                    categoryName = item.category?.name,
                    isArchived = true,
                    onClick = { navController.navigate(NavigationRoutes.UPDATE_REMINDER_PREFIX + reminder.id) },
                    onLongClick = { reminderToDelete = reminder },
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.onAction(RemindersAction.ToggleDone(reminder))
                    }
                )
            }
        }
    }
}
