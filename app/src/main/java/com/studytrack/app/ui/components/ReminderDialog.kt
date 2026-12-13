package com.studytrack.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.studytrack.app.R
import com.studytrack.app.data.local.model.RepeatInterval
import com.studytrack.app.data.local.model.SubjectWithChapters
import com.studytrack.app.util.DateTimeUtils
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderEditorDialog(
    title: String,
    subjects: List<SubjectWithChapters>,
    initialSubjectId: Long? = null,
    initialChapterId: Long? = null,
    initialScheduledMillis: Long? = null,
    initialNote: String = "",
    initialRepeat: RepeatInterval = RepeatInterval.ONCE,
    onDismiss: () -> Unit,
    onConfirm: (subjectId: Long, chapterId: Long, scheduledAtMillis: Long, note: String, repeat: RepeatInterval) -> Unit
) {
    val subjectsWithChapters = remember(subjects) {
        subjects.filter { it.chapters.isNotEmpty() }
    }

    var selectedSubjectId by remember {
        mutableLongStateOf(
            initialSubjectId
                ?: subjectsWithChapters.firstOrNull()?.subject?.id
                ?: 0L
        )
    }

    val currentChapters = remember(selectedSubjectId, subjectsWithChapters) {
        subjectsWithChapters.find { it.subject.id == selectedSubjectId }?.sortedChapters.orEmpty()
    }

    var selectedChapterId by remember(selectedSubjectId) {
        mutableLongStateOf(
            if (initialChapterId != null && currentChapters.any { it.id == initialChapterId }) {
                initialChapterId
            } else {
                currentChapters.firstOrNull()?.id ?: 0L
            }
        )
    }

    val initialDateTime = remember(initialScheduledMillis) {
        if (initialScheduledMillis != null) {
            DateTimeUtils.epochMillisToLocalDateTime(initialScheduledMillis)
        } else {
            DateTimeUtils.epochMillisToLocalDateTime(System.currentTimeMillis() + 3600_000L)
        }
    }

    var selectedDate by remember { mutableStateOf(initialDateTime.toLocalDate()) }
    var selectedTime by remember { mutableStateOf(initialDateTime.toLocalTime().withSecond(0).withNano(0)) }
    var note by remember { mutableStateOf(initialNote) }
    var selectedRepeat by remember { mutableStateOf(initialRepeat) }
    var showPastWarning by remember { mutableStateOf(false) }

    var subjectExpanded by remember { mutableStateOf(false) }
    var chapterExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val selectedSubjectName = subjectsWithChapters.find { it.subject.id == selectedSubjectId }?.subject?.name ?: ""
    val selectedChapterName = currentChapters.find { it.id == selectedChapterId }?.name ?: ""

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            if (subjectsWithChapters.isEmpty()) {
                Text(stringResource(R.string.error_no_subjects_for_reminder))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = subjectExpanded,
                        onExpandedChange = { subjectExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedSubjectName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.select_subject)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = subjectExpanded,
                            onDismissRequest = { subjectExpanded = false }
                        ) {
                            subjectsWithChapters.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item.subject.name) },
                                    onClick = {
                                        selectedSubjectId = item.subject.id
                                        selectedChapterId = item.sortedChapters.firstOrNull()?.id ?: 0L
                                        subjectExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = chapterExpanded,
                        onExpandedChange = { chapterExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedChapterName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.select_chapter)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = chapterExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = chapterExpanded,
                            onDismissRequest = { chapterExpanded = false }
                        ) {
                            currentChapters.forEach { chapter ->
                                DropdownMenuItem(
                                    text = { Text(chapter.name) },
                                    onClick = {
                                        selectedChapterId = chapter.id
                                        chapterExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(DateTimeUtils.formatMediumDate(selectedDate))
                        }

                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            val previewMillis = DateTimeUtils.combineDateAndTimeToMillis(selectedDate, selectedTime)
                            Text(DateTimeUtils.formatTime(previewMillis))
                        }
                    }

                    Text(
                        text = stringResource(R.string.repeat_label),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RepeatInterval.entries.forEach { interval ->
                            val label = when (interval) {
                                RepeatInterval.ONCE -> stringResource(R.string.repeat_once)
                                RepeatInterval.DAILY -> stringResource(R.string.repeat_daily)
                                RepeatInterval.WEEKLY -> stringResource(R.string.repeat_weekly)
                            }
                            FilterChip(
                                selected = selectedRepeat == interval,
                                onClick = { selectedRepeat = interval },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(stringResource(R.string.reminder_note)) },
                        placeholder = { Text(stringResource(R.string.reminder_note_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (showPastWarning) {
                        Text(
                            text = stringResource(R.string.error_past_reminder_warning),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (subjectsWithChapters.isNotEmpty()) {
                Button(onClick = {
                    val millis = DateTimeUtils.combineDateAndTimeToMillis(selectedDate, selectedTime)
                    if (millis <= System.currentTimeMillis()) {
                        showPastWarning = true
                    } else if (selectedSubjectId > 0L && selectedChapterId > 0L) {
                        onConfirm(selectedSubjectId, selectedChapterId, millis, note, selectedRepeat)
                    }
                }) {
                    Text(stringResource(R.string.save))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { utcMillis ->
                        selectedDate = Instant.ofEpochMilli(utcMillis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        showPastWarning = false
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.select_time)) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                    showPastWarning = false
                    showTimePicker = false
                }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
