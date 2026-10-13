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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.myfirstkmp.helpers.formatForDisplay
import com.example.myfirstkmp.viewModels.RemindersAction
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.views.theme.LocalAppDimensions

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

    val appDimensions = LocalAppDimensions.current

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
                title = { Text(stringResource(R.string.archive_page_title)) },
                navigationIcon = {
                    IconButton(onClick = navController::popBackStack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
        ) {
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
                                    onClick = { navController.navigate("updateReminder/${id}") },
                                    onLongClick = { reminderToDelete = this })
                                .padding(
                                    horizontal = appDimensions.paddingExtraSmall,
                                    vertical = appDimensions.paddingSmall
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = isDone,
                                onCheckedChange = { 
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.onAction(RemindersAction.ToggleDone(this@with)) 
                                },
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 4.dp, end = 8.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(appDimensions.paddingNano))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(appDimensions.paddingSmall),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    dueDate?.let { date ->
                                        Text(
                                            text = "📅 ${date.formatForDisplay()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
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
