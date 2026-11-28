package com.example.myfirstkmp.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.example.myfirstkmp.R
import com.example.myfirstkmp.views.constants.AppDimensions
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.viewModels.RemindersAction
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.views.constants.NavigationRoutes
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RemindersViewModel,
    navController: NavController,
) {
    val reminders by viewModel.detailedReminders.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val quoteOfDay by viewModel.quoteOfDay.collectAsState()

    val haptic = LocalHapticFeedback.current
    var reminderToDelete by remember { mutableStateOf<Reminder?>(null) }
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(10.seconds)
            currentTime = System.currentTimeMillis()
        }
    }

    reminderToDelete?.let { reminder ->
        AlertDialog(
            onDismissRequest = { reminderToDelete = null },
            title = { Text(stringResource(R.string.delete_reminder_question)) },
            text = { Text(stringResource(R.string.delete_reminder_undo_confirmation, reminder.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onAction(RemindersAction.DeleteReminder(reminder))
                        reminderToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { reminderToDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDimensions.dp24, vertical = AppDimensions.dp12)
                    .clip(RoundedCornerShape(AppDimensions.dp24))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = AppDimensions.dp8, vertical = AppDimensions.dp6),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(
                    onClick = { navController.navigate(NavigationRoutes.ARCHIVE) },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Archive, contentDescription = null)
                    Text(stringResource(R.string.archive), modifier = Modifier.padding(start = AppDimensions.dp6))
                }

                TextButton(
                    onClick = { navController.navigate(NavigationRoutes.SETTINGS) },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Text(stringResource(R.string.settings), modifier = Modifier.padding(start = AppDimensions.dp6))
                }

                FloatingActionButton(
                    onClick = { navController.navigate(NavigationRoutes.ADD_REMINDER) },
                    modifier = Modifier.size(AppDimensions.dp48),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_reminder_accessibility))
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = AppDimensions.dp20,
                end = AppDimensions.dp20,
                top = AppDimensions.dp28,
                bottom = AppDimensions.dp20
            ),
            verticalArrangement = Arrangement.spacedBy(AppDimensions.dp14)
        ) {
            item {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                val quoteText = quoteOfDay?.q
                    ?: stringResource(R.string.default_quote_text)
                val quoteAuthor = quoteOfDay?.a
                    ?: stringResource(R.string.default_quote_author)

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(AppDimensions.dp24),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Column(
                        modifier = Modifier.padding(AppDimensions.dp20)
                    ) {
                        Text(
                            text = stringResource(R.string.home_quote_eyebrow),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(AppDimensions.dp12))
                        Text(
                            text = stringResource(R.string.home_quote_format, quoteText),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(AppDimensions.dp8))
                        Text(
                            text = stringResource(R.string.home_author_format, quoteAuthor),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        viewModel.onAction(RemindersAction.UpdateSearchQuery(it))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(AppDimensions.dp16),
                    placeholder = { Text(stringResource(R.string.search_reminders)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    viewModel.onAction(
                                        RemindersAction.UpdateSearchQuery("")
                                    )
                                }
                            ) {
                                Text(stringResource(R.string.clear))
                            }
                        }
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppDimensions.dp4),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.your_reminders),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.upcoming),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (reminders.isEmpty()) {
                item {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            stringResource(R.string.empty_reminders)
                        } else {
                            stringResource(R.string.empty_search_results)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = AppDimensions.dp28),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(reminders, key = { it.reminder.id }) { item ->
                ReminderListCard(
                    reminder = item.reminder,
                    priorityName = item.priority?.name,
                    categoryName = item.category?.name,
                    isArchived = false,
                    isOverdue = viewModel.isReminderOverdue(
                        item.reminder,
                        currentTime
                    ),
                    onClick = {
                        navController.navigate(
                            NavigationRoutes.UPDATE_REMINDER_PREFIX + item.reminder.id
                        )
                    },
                    onLongClick = {
                        reminderToDelete = item.reminder
                    },
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.onAction(
                            RemindersAction.ToggleDone(item.reminder)
                        )
                    }
                )
            }
        }
    }
}
