package com.example.myfirstkmp.views

import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableLongStateOf
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myfirstkmp.R
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.data.enums.RecurrenceType
import com.example.myfirstkmp.viewModels.RemindersAction
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.views.theme.LocalAppDimensions
import com.example.myfirstkmp.helpers.formatForDisplay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RemindersViewModel,
    navController: NavController,
) {
    val reminders by viewModel.detailedReminders.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val quoteOfDay by viewModel.quoteOfDay.collectAsState()

    val appDimensions = LocalAppDimensions.current
    val haptic = LocalHapticFeedback.current

    var reminderToDelete by remember{mutableStateOf<Reminder?>(null)}

    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(10_000.milliseconds)
            currentTime = System.currentTimeMillis()
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    reminderToDelete?.let { reminder ->
        ModalBottomSheet(
            onDismissRequest = { reminderToDelete = null },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.delete_reminder_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.delete_reminder_confirmation, reminder.title),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = { reminderToDelete = null }) {
                        Text(stringResource(R.string.cancel))
                    }
                    Button(
                        onClick = {
                            viewModel.onAction(RemindersAction.DeleteReminder(reminder))
                            reminderToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(R.string.delete))
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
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
                        modifier = Modifier.padding(appDimensions.paddingSmall).weight(1f)
                    ) { Text(stringResource(R.string.archive))}
                    Button(
                        onClick = { navController.navigate("settings") },
                        modifier = Modifier.padding(appDimensions.paddingSmall).weight(1f)
                    ) { Text(stringResource(R.string.settings))}
                    FloatingActionButton(
                        onClick = { navController.navigate("addReminder") },
                        shape = CircleShape,
                        modifier = Modifier.padding(appDimensions.paddingSmall)
                    ) {
                        Text(stringResource(R.string.add_button))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
        ) {
            quoteOfDay?.let { quote ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = appDimensions.paddingMedium)
                        .padding(bottom = appDimensions.paddingSmall),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "\"${quote.q}\" - ${quote.a}",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            SearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = searchQuery,
                        onQueryChange = { newQuery ->
                            viewModel.onAction(RemindersAction.UpdateSearchQuery(newQuery))
                        },
                        onSearch = {},
                        expanded = false,
                        onExpandedChange = {},
                        placeholder = { Text(text = stringResource(R.string.search_reminders)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    viewModel.onAction(RemindersAction.UpdateSearchQuery(""))
                                }) {
                                    Text(stringResource(R.string.clear_search))
                                }
                            }
                        }
                    )
                },
                expanded = false,
                onExpandedChange = {},
                modifier = Modifier
                    .padding(appDimensions.paddingSmall)
                    .fillMaxWidth(),
                windowInsets = WindowInsets(0),
                content = {}
            )

            LazyColumn {
                items(reminders, key = { it.reminder.id }) { item ->
                    with(item.reminder) {
                        val isOverdue = viewModel.isReminderOverdue(this, currentTime)

                        val textColor = if (isOverdue) MaterialTheme.colorScheme.error else androidx.compose.ui.graphics.Color.Unspecified

                        Row(
                            modifier = Modifier
                                .padding(appDimensions.paddingSmall)
                                .fillMaxWidth()
                                .padding(vertical = appDimensions.paddingMedium)
                                .border(
                                    appDimensions.borderMedium,
                                    MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(appDimensions.cornerRadiusLarge)
                                )
                                .combinedClickable(
                                    onClick = { navController.navigate("updateReminder/${id}")},
                                    onLongClick = { reminderToDelete = this }
                                )
                                .padding(
                                    horizontal = appDimensions.paddingExtraSmall,
                                    vertical = appDimensions.paddingSmall
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isDone,
                                onCheckedChange = { 
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.onAction(RemindersAction.ToggleDone(this@with)) 
                                },
                            )
                            Column(modifier = Modifier.weight(1f).padding(start = appDimensions.paddingMicro, end = appDimensions.paddingSmall)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = textColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(appDimensions.paddingNano))
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(appDimensions.paddingMicro))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(appDimensions.paddingSmall),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    dueDate?.let { date ->
                                        Text(
                                            text = "📅 ${date.formatForDisplay()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    if (recurrence != RecurrenceType.NONE.name) {
                                        Text(
                                            text = "🔁 $recurrence",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(appDimensions.paddingMicro))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(appDimensions.paddingSmall),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    item.priority?.name?.let { priorityName ->
                                        if (priorityName.isNotBlank()) {
                                            Text(
                                                text = "🚩 $priorityName",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                    item.category?.name?.let { categoryName ->
                                        if (categoryName.isNotBlank()) {
                                            Text(
                                                text = "🏷️ $categoryName",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
