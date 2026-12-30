package com.studytrack.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.app.R
import com.studytrack.app.data.local.entity.ExamEntity
import com.studytrack.app.data.preferences.UserPreferences
import com.studytrack.app.data.remote.RoutineAiScanner
import com.studytrack.app.data.remote.ScannedExam
import kotlinx.coroutines.launch
import com.studytrack.app.ui.components.ConfirmDeleteDialog
import com.studytrack.app.ui.components.StudyTrackCard
import com.studytrack.app.ui.viewmodel.ExamItemUi
import com.studytrack.app.ui.viewmodel.ExamsViewModel
import com.studytrack.app.util.DateTimeUtils
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsScreen(
    examsViewModel: ExamsViewModel
) {
    val state by examsViewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userPrefs = remember { UserPreferences(context) }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingExam by remember { mutableStateOf<ExamEntity?>(null) }
    var deletingExam by remember { mutableStateOf<ExamEntity?>(null) }

    var isScanningRoutine by remember { mutableStateOf(false) }
    var scannedResults by remember { mutableStateOf<List<ScannedExam>?>(null) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var showMissingKeyDialog by remember { mutableStateOf(false) }
    var quickApiKeyInput by remember { mutableStateOf("") }

    val routinePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val proxyUrl = userPrefs.getRoutineProxyUrl()
            val apiKey = userPrefs.getGeminiApiKey()
            if (proxyUrl.isBlank() && apiKey.isBlank()) {
                quickApiKeyInput = ""
                showMissingKeyDialog = true
            } else {
                isScanningRoutine = true
                scope.launch {
                    val result = RoutineAiScanner.scanRoutine(context, proxyUrl, apiKey, uri)
                    isScanningRoutine = false
                    result.fold(
                        onSuccess = { list ->
                            if (list.isEmpty()) {
                                scanError = context.getString(R.string.ai_scan_empty)
                            } else {
                                scannedResults = list
                            }
                        },
                        onFailure = { err ->
                            scanError = err.localizedMessage ?: context.getString(R.string.ai_scan_failed)
                        }
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.exams_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = {
                        if (userPrefs.getRoutineProxyUrl().isBlank() && userPrefs.getGeminiApiKey().isBlank()) {
                            quickApiKeyInput = ""
                            showMissingKeyDialog = true
                        } else {
                            routinePickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = stringResource(R.string.ai_scan_routine_button),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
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
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_exam))
            }
        }
    ) { padding ->
        if (state.upcomingExams.isEmpty() && state.pastExams.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_exams),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.nearestExam?.let { nearest ->
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Event,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.nearest_exam),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = nearest.exam.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = DateTimeUtils.formatMediumDate(
                                            LocalDate.ofEpochDay(nearest.exam.examDateEpochDay)
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = formatExamCountdown(nearest.daysRemaining),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                if (nearest.exam.alarmEnabled) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Alarm,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp),
                                            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                        )
                                        Text(
                                            text = formatExamAlarmBadge(
                                                hour = nearest.exam.alarmHour,
                                                minute = nearest.exam.alarmMinute,
                                                daysBefore = nearest.exam.alarmDaysBefore
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(items = state.upcomingExams, key = { "up_${it.exam.id}" }) { item ->
                    ExamRowCard(
                        item = item,
                        onEdit = { editingExam = item.exam },
                        onDelete = { deletingExam = item.exam }
                    )
                }

                items(items = state.pastExams, key = { "past_${it.exam.id}" }) { item ->
                    ExamRowCard(
                        item = item,
                        onEdit = { editingExam = item.exam },
                        onDelete = { deletingExam = item.exam }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        ExamEditorDialog(
            title = stringResource(R.string.add_exam),
            onDismiss = { showAddDialog = false },
            onConfirm = { name, epochDay, notes, alarmEnabled, alarmHour, alarmMinute, alarmDaysBefore ->
                examsViewModel.addExam(
                    name = name,
                    examDateEpochDay = epochDay,
                    notes = notes,
                    alarmEnabled = alarmEnabled,
                    alarmHour = alarmHour,
                    alarmMinute = alarmMinute,
                    alarmDaysBefore = alarmDaysBefore
                )
                showAddDialog = false
            }
        )
    }

    editingExam?.let { exam ->
        ExamEditorDialog(
            title = stringResource(R.string.edit_exam),
            initialName = exam.name,
            initialDate = LocalDate.ofEpochDay(exam.examDateEpochDay),
            initialNotes = exam.notes,
            initialAlarmEnabled = exam.alarmEnabled,
            initialAlarmHour = exam.alarmHour,
            initialAlarmMinute = exam.alarmMinute,
            initialAlarmDaysBefore = exam.alarmDaysBefore,
            onDismiss = { editingExam = null },
            onConfirm = { name, epochDay, notes, alarmEnabled, alarmHour, alarmMinute, alarmDaysBefore ->
                examsViewModel.updateExam(
                    exam = exam,
                    newName = name,
                    newDateEpochDay = epochDay,
                    newNotes = notes,
                    alarmEnabled = alarmEnabled,
                    alarmHour = alarmHour,
                    alarmMinute = alarmMinute,
                    alarmDaysBefore = alarmDaysBefore
                )
                editingExam = null
            }
        )
    }

    deletingExam?.let { exam ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_exam_title),
            message = stringResource(R.string.delete_exam_message, exam.name),
            onDismiss = { deletingExam = null },
            onConfirm = {
                examsViewModel.deleteExam(exam)
                deletingExam = null
            }
        )
    }

    if (showMissingKeyDialog) {
        AlertDialog(
            onDismissRequest = { showMissingKeyDialog = false },
            title = { Text(stringResource(R.string.ai_scanner_section)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.ai_missing_key_desc),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = quickApiKeyInput,
                        onValueChange = { quickApiKeyInput = it },
                        label = { Text(stringResource(R.string.ai_api_key_label)) },
                        placeholder = { Text(stringResource(R.string.ai_api_key_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = quickApiKeyInput.isNotBlank(),
                    onClick = {
                        userPrefs.setGeminiApiKey(quickApiKeyInput)
                        showMissingKeyDialog = false
                        routinePickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                    }
                ) {
                    Text(stringResource(R.string.ai_save_and_scan))
                }
            },
            dismissButton = {
                TextButton(onClick = { showMissingKeyDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (isScanningRoutine) {
        AlertDialog(
            onDismissRequest = {},
            title = null,
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(44.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.ai_scanning_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = stringResource(R.string.ai_scanning_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {}
        )
    }

    scanError?.let { msg ->
        AlertDialog(
            onDismissRequest = { scanError = null },
            title = { Text(stringResource(R.string.ai_scan_error_title)) },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { scanError = null }) {
                    Text(stringResource(R.string.ok))
                }
            }
        )
    }

    scannedResults?.let { list ->
        var selectedIndices by remember(list) { mutableStateOf(list.indices.toSet()) }
        var enableAlarmsForAll by remember(list) { mutableStateOf(true) }
        var defaultDaysBefore by remember(list) { mutableIntStateOf(0) }

        val daysBeforeOptions = listOf(
            0 to R.string.exam_alarm_day_of,
            1 to R.string.exam_alarm_1_day_before,
            2 to R.string.exam_alarm_2_days_before
        )

        AlertDialog(
            onDismissRequest = { scannedResults = null },
            title = { Text(stringResource(R.string.ai_scan_preview_title, list.size)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.exam_alarm_toggle),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = enableAlarmsForAll,
                            onCheckedChange = { enableAlarmsForAll = it }
                        )
                    }
                    if (enableAlarmsForAll) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(items = daysBeforeOptions, key = { it.first }) { (d, labelRes) ->
                                FilterChip(
                                    selected = defaultDaysBefore == d,
                                    onClick = { defaultDaysBefore = d },
                                    label = { Text(stringResource(labelRes)) }
                                )
                            }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(items = list.withIndex().toList(), key = { it.index }) { (idx, item) ->
                            val isChecked = idx in selectedIndices
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        selectedIndices = if (checked) {
                                            selectedIndices + idx
                                        } else {
                                            selectedIndices - idx
                                        }
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${DateTimeUtils.formatMediumDate(LocalDate.ofEpochDay(item.dateEpochDay))} • ${formatAlarmTime(item.alarmHour, item.alarmMinute)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = selectedIndices.isNotEmpty(),
                    onClick = {
                        selectedIndices.sorted().forEach { idx ->
                            val e = list[idx]
                            examsViewModel.addExam(
                                name = e.name,
                                examDateEpochDay = e.dateEpochDay,
                                notes = e.notes,
                                alarmEnabled = enableAlarmsForAll,
                                alarmHour = e.alarmHour,
                                alarmMinute = e.alarmMinute,
                                alarmDaysBefore = defaultDaysBefore
                            )
                        }
                        scannedResults = null
                    }
                ) {
                    Text(stringResource(R.string.ai_add_selected, selectedIndices.size))
                }
            },
            dismissButton = {
                TextButton(onClick = { scannedResults = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun ExamRowCard(
    item: ExamItemUi,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val exam = item.exam
    StudyTrackCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exam.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = DateTimeUtils.formatMediumDate(LocalDate.ofEpochDay(exam.examDateEpochDay)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (exam.alarmEnabled) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = formatExamAlarmBadge(
                                hour = exam.alarmHour,
                                minute = exam.alarmMinute,
                                daysBefore = exam.alarmDaysBefore
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (exam.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = exam.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = formatExamCountdown(item.daysRemaining),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (item.daysRemaining >= 0) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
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
    }
}

@Composable
private fun formatExamCountdown(daysRemaining: Long): String {
    return when {
        daysRemaining == 0L -> stringResource(R.string.exam_today)
        daysRemaining == 1L -> stringResource(R.string.one_day_left)
        daysRemaining > 1L -> stringResource(R.string.days_left, daysRemaining)
        else -> stringResource(R.string.exam_passed, abs(daysRemaining))
    }
}

private fun formatAlarmTime(hour: Int, minute: Int): String {
    val time = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    return time.format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))
}

@Composable
private fun formatExamAlarmBadge(hour: Int, minute: Int, daysBefore: Int): String {
    val timeStr = formatAlarmTime(hour, minute)
    return when (daysBefore) {
        0 -> stringResource(R.string.exam_alarm_on_day_short, timeStr)
        1 -> stringResource(R.string.exam_alarm_1d_before_short, timeStr)
        else -> stringResource(R.string.exam_alarm_nd_before_short, timeStr, daysBefore)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamEditorDialog(
    title: String,
    initialName: String = "",
    initialDate: LocalDate = DateTimeUtils.today().plusDays(7),
    initialNotes: String = "",
    initialAlarmEnabled: Boolean = false,
    initialAlarmHour: Int = 8,
    initialAlarmMinute: Int = 0,
    initialAlarmDaysBefore: Int = 0,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        epochDay: Long,
        notes: String,
        alarmEnabled: Boolean,
        alarmHour: Int,
        alarmMinute: Int,
        alarmDaysBefore: Int
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedDate by remember { mutableStateOf(initialDate) }
    var notes by remember { mutableStateOf(initialNotes) }
    var alarmEnabled by remember { mutableStateOf(initialAlarmEnabled) }
    var alarmHour by remember { mutableIntStateOf(initialAlarmHour) }
    var alarmMinute by remember { mutableIntStateOf(initialAlarmMinute) }
    var alarmDaysBefore by remember { mutableIntStateOf(initialAlarmDaysBefore) }
    var showError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val alarmOptions = listOf(
        0 to R.string.exam_alarm_day_of,
        1 to R.string.exam_alarm_1_day_before,
        2 to R.string.exam_alarm_2_days_before,
        3 to R.string.exam_alarm_3_days_before,
        7 to R.string.exam_alarm_7_days_before
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text(stringResource(R.string.exam_name)) },
                    placeholder = { Text(stringResource(R.string.exam_name_hint)) },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.required_field)) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${stringResource(R.string.exam_date)}: ${DateTimeUtils.formatMediumDate(selectedDate)}")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = null,
                            tint = if (alarmEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text(
                            text = stringResource(R.string.exam_alarm_toggle),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = alarmEnabled,
                        onCheckedChange = { alarmEnabled = it }
                    )
                }
                if (alarmEnabled) {
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Alarm, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "${stringResource(R.string.exam_alarm_time)}: ${formatAlarmTime(alarmHour, alarmMinute)}"
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(items = alarmOptions, key = { it.first }) { (days, labelRes) ->
                            FilterChip(
                                selected = alarmDaysBefore == days,
                                onClick = { alarmDaysBefore = days },
                                label = { Text(stringResource(labelRes)) }
                            )
                        }
                    }
                    val alarmDate = selectedDate.minusDays(alarmDaysBefore.toLong())
                    Text(
                        text = stringResource(
                            R.string.exam_alarm_preview,
                            DateTimeUtils.formatMediumDate(alarmDate),
                            formatAlarmTime(alarmHour, alarmMinute)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.exam_notes)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank()) {
                    showError = true
                } else {
                    onConfirm(
                        name.trim(),
                        selectedDate.toEpochDay(),
                        notes.trim(),
                        alarmEnabled,
                        alarmHour,
                        alarmMinute,
                        alarmDaysBefore
                    )
                }
            }) {
                Text(stringResource(R.string.save))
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
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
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
            initialHour = alarmHour,
            initialMinute = alarmMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.exam_alarm_time)) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    alarmHour = timePickerState.hour
                    alarmMinute = timePickerState.minute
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
