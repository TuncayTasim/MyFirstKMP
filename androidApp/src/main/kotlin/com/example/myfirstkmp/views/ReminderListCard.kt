package com.example.myfirstkmp.views

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.example.myfirstkmp.data.enums.RecurrenceType
import com.example.myfirstkmp.data.models.Reminder
import com.example.myfirstkmp.R
import com.example.myfirstkmp.views.constants.AppDimensions
import com.example.myfirstkmp.views.constants.AppOpacity
import com.example.myfirstkmp.helpers.formatForDisplay

@Composable
fun ReminderListCard(
    reminder: Reminder,
    priorityName: String?,
    categoryName: String?,
    isArchived: Boolean,
    isOverdue: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCheckedChange: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        ),
        shape = RoundedCornerShape(AppDimensions.dp18),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha12Percent)
    ) {
        Row(
            modifier = Modifier.padding(end = AppDimensions.dp14),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(AppDimensions.dp4)
                    .heightIn(min = AppDimensions.dp92)
                    .background(MaterialTheme.colorScheme.secondary)
            )
            Checkbox(
                checked = reminder.isDone,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.secondary,
                    checkmarkColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier.padding(start = AppDimensions.dp4),
                onCheckedChange = { onCheckedChange() }
            )
            Column(
                modifier = Modifier.weight(1f).padding(start = AppDimensions.dp4, top = AppDimensions.dp14, bottom = AppDimensions.dp14)
            ) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isArchived) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else if (isOverdue) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (isArchived) TextDecoration.LineThrough else TextDecoration.None
                )
                if (reminder.description.isNotBlank()) {
                    Text(
                        text = reminder.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = AppDimensions.dp4)
                    )
                }
                if (reminder.dueDate != null || reminder.recurrence != RecurrenceType.NONE.name) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AppDimensions.dp12),
                        modifier = Modifier.padding(top = AppDimensions.dp8)
                    ) {
                        reminder.dueDate?.let {
                            Text(
                                text = stringResource(R.string.reminder_date_format, it.formatForDisplay()),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOverdue && !isArchived) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        if (reminder.recurrence != RecurrenceType.NONE.name) {
                            Text(
                                text = stringResource(R.string.reminder_recurrence_format, reminder.recurrence),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                val badges = listOfNotNull(
                    priorityName?.takeIf(String::isNotBlank),
                    categoryName?.takeIf(String::isNotBlank)
                )
                if (badges.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AppDimensions.dp6),
                        modifier = Modifier.padding(top = AppDimensions.dp8)
                    ) {
                        badges.forEach { badge ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha30Percent)
                            ) {
                                Text(
                                    text = badge.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = AppDimensions.dp10, vertical = AppDimensions.dp4)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
