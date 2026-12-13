package com.studytrack.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.app.R
import com.studytrack.app.data.local.entity.ReminderEntity
import com.studytrack.app.data.local.model.ReminderWithDetails
import com.studytrack.app.data.local.model.RepeatInterval
import com.studytrack.app.ui.components.ReminderEditorDialog
import com.studytrack.app.ui.components.StudyTrackCard
import com.studytrack.app.ui.theme.StatusCompletedColor
import com.studytrack.app.ui.theme.StatusMissedColor
import com.studytrack.app.ui.theme.StatusNotStartedColor
import com.studytrack.app.ui.viewmodel.ReminderFilter
import com.studytrack.app.ui.viewmodel.RemindersViewModel
import com.studytrack.app.ui.viewmodel.RoutineViewMode
import com.studytrack.app.util.DateTimeUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    remindersViewModel: RemindersViewModel
) {
    val state by remindersViewModel.uiState.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.reminders_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_reminder))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = state.viewMode == RoutineViewMode.LIST,
                        onClick = { remindersViewModel.setViewMode(RoutineViewMode.LIST) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text(stringResource(R.string.view_list))
                    }
                    SegmentedButton(
                        selected = state.viewMode == RoutineViewMode.CALENDAR,
                        onClick = { remindersViewModel.setViewMode(RoutineViewMode.CALENDAR) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text(stringResource(R.string.view_calendar))
                    }
                }
            }

            if (state.viewMode == RoutineViewMode.CALENDAR) {
                item {
                    RoutineCalendarCard(
                        currentMonth = state.currentMonth,
                        selectedDate = state.selectedDate,
                        datesWithReminders = state.datesWithReminders,
                        onMonthChange = { remindersViewModel.changeMonth(it) },
                        onSelectDate = { remindersViewModel.selectDate(it) }
                    )
                }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = state.filter == ReminderFilter.UPCOMING,
                                onClick = { remindersViewModel.setFilter(ReminderFilter.UPCOMING) },
                                label = { Text("${stringResource(R.string.filter_upcoming)} (${state.upcomingCount})") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.filter == ReminderFilter.MISSED,
                                onClick = { remindersViewModel.setFilter(ReminderFilter.MISSED) },
                                label = { Text("${stringResource(R.string.filter_missed)} (${state.missedCount})") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.filter == ReminderFilter.COMPLETED,
                                onClick = { remindersViewModel.setFilter(ReminderFilter.COMPLETED) },
                                label = { Text("${stringResource(R.string.filter_completed)} (${state.completedCount})") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.filter == ReminderFilter.ALL,
                                onClick = { remindersViewModel.setFilter(ReminderFilter.ALL) },
                                label = { Text(stringResource(R.string.filter_all)) }
                            )
                        }
                    }
                }
            }

            if (state.filteredReminders.isEmpty()) {
                item {
                    StudyTrackCard {
                        Text(
                            text = stringResource(R.string.no_reminders),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(state.filteredReminders, key = { it.reminder.id }) { item ->
                    ReminderRowCard(
                        item = item,
                        onToggleEnabled = { enabled ->
                            remindersViewModel.toggleEnabled(item.reminder, enabled)
                        },
                        onToggleCompleted = {
                            remindersViewModel.markCompleted(item.reminder, !item.reminder.isCompleted)
                        },
                        onEdit = { editingReminder = item.reminder },
                        onDelete = { remindersViewModel.deleteReminder(item.reminder) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        ReminderEditorDialog(
            title = stringResource(R.string.add_reminder),
            subjects = state.subjects,
            onDismiss = { showAddDialog = false },
            onConfirm = { subId, chapId, millis, note, repeat ->
                remindersViewModel.addReminder(subId, chapId, millis, note, repeat)
                showAddDialog = false
            }
        )
    }

    editingReminder?.let { existing ->
        ReminderEditorDialog(
            title = stringResource(R.string.edit_reminder),
            subjects = state.subjects,
            initialSubjectId = existing.subjectId,
            initialChapterId = existing.chapterId,
            initialScheduledMillis = existing.scheduledAtMillis,
            initialNote = existing.note,
            initialRepeat = existing.repeatInterval,
            onDismiss = { editingReminder = null },
            onConfirm = { subId, chapId, millis, note, repeat ->
                remindersViewModel.updateReminder(existing, subId, chapId, millis, note, repeat)
                editingReminder = null
            }
        )
    }
}

@Composable
private fun ReminderRowCard(
    item: ReminderWithDetails,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val reminder = item.reminder
    val now = System.currentTimeMillis()
    val isMissed = !reminder.isCompleted && reminder.scheduledAtMillis < now

    StudyTrackCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(item.subject?.colorHex ?: 0xFF1565C0L))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.subject?.name ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.chapter?.name ?: "",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (reminder.repeatInterval != RepeatInterval.ONCE) {
                val repeatText = if (reminder.repeatInterval == RepeatInterval.DAILY) {
                    stringResource(R.string.repeat_daily)
                } else {
                    stringResource(R.string.repeat_weekly)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = repeatText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (reminder.isCompleted) {
                StatusPill(stringResource(R.string.completed_badge), StatusCompletedColor)
            } else if (isMissed) {
                StatusPill(stringResource(R.string.missed_badge), StatusMissedColor)
            } else if (!reminder.isEnabled) {
                StatusPill(stringResource(R.string.disabled_badge), StatusNotStartedColor)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = DateTimeUtils.formatDateTime(reminder.scheduledAtMillis),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (reminder.note.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = reminder.note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleCompleted) {
                    Icon(
                        imageVector = if (reminder.isCompleted) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.CheckCircleOutline
                        },
                        contentDescription = stringResource(R.string.mark_completed),
                        tint = if (reminder.isCompleted) StatusCompletedColor else MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (!reminder.isCompleted) {
                Switch(
                    checked = reminder.isEnabled,
                    onCheckedChange = onToggleEnabled
                )
            }
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun RoutineCalendarCard(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    datesWithReminders: Set<LocalDate>,
    onMonthChange: (Long) -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val locale = Locale.getDefault()
    val today = DateTimeUtils.today()
    val firstDayOfMonth = currentMonth.atDay(1)
    val firstDayOffset = firstDayOfMonth.dayOfWeek.value % 7
    val daysInMonth = currentMonth.lengthOfMonth()

    StudyTrackCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onMonthChange(-1L) }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null)
            }
            Text(
                text = "${currentMonth.month.getDisplayName(TextStyle.FULL, locale)} ${currentMonth.year}",
                style = MaterialTheme.typography.titleMedium
            )
            IconButton(onClick = { onMonthChange(1L) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = null)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            val daysHeader = listOf(
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
            )
            daysHeader.forEach { dow ->
                Text(
                    text = dow.getDisplayName(TextStyle.NARROW, locale),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        val totalCells = firstDayOffset + daysInMonth
        val rows = (totalCells + 6) / 7
        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayNumber = cellIndex - firstDayOffset + 1
                    if (dayNumber in 1..daysInMonth) {
                        val date = currentMonth.atDay(dayNumber)
                        val isSelected = date == selectedDate
                        val isToday = date == today
                        val hasDot = date in datesWithReminders

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { onSelectDate(date) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = dayNumber.toString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (hasDot) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.primary
                                            )
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(5.dp))
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
