package com.studytrack.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.app.R
import com.studytrack.app.ui.components.AnimatedProgressBar
import com.studytrack.app.ui.components.StudyTrackCard
import com.studytrack.app.ui.components.WeeklyStudyBarChart
import com.studytrack.app.ui.viewmodel.StatisticsViewModel
import com.studytrack.app.ui.viewmodel.StatsPeriod
import com.studytrack.app.util.DateTimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    statisticsViewModel: StatisticsViewModel
) {
    val state by statisticsViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var subjectExpanded by remember { mutableStateOf(false) }
    var chapterExpanded by remember { mutableStateOf(false) }

    val selectedSubject = state.subjects.find { it.subject.id == state.timer.selectedSubjectId }
    val chaptersForSubject = selectedSubject?.sortedChapters.orEmpty()
    val selectedChapter = chaptersForSubject.find { it.id == state.timer.selectedChapterId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.statistics_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Study Timer Card with Stopwatch / Pomodoro 25m mode
            item {
                StudyTrackCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.study_timer),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = when {
                                state.timer.isRunning -> stringResource(R.string.timer_running)
                                state.timer.isPaused -> stringResource(R.string.timer_paused)
                                else -> stringResource(R.string.timer_ready)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = !state.timer.isPomodoroMode,
                            enabled = !state.timer.isRunning && !state.timer.isPaused,
                            onClick = { statisticsViewModel.setPomodoroMode(false) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text(stringResource(R.string.mode_stopwatch))
                        }
                        SegmentedButton(
                            selected = state.timer.isPomodoroMode,
                            enabled = !state.timer.isRunning && !state.timer.isPaused,
                            onClick = { statisticsViewModel.setPomodoroMode(true) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text(stringResource(R.string.mode_pomodoro))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = DateTimeUtils.formatDurationSeconds(state.timer.displaySeconds),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (state.subjects.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = subjectExpanded,
                                onExpandedChange = {
                                    if (!state.timer.isRunning) subjectExpanded = it
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedSubject?.subject?.name ?: "",
                                    onValueChange = {},
                                    readOnly = true,
                                    enabled = !state.timer.isRunning,
                                    label = { Text(stringResource(R.string.select_subject)) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded)
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = subjectExpanded,
                                    onDismissRequest = { subjectExpanded = false }
                                ) {
                                    state.subjects.forEach { item ->
                                        DropdownMenuItem(
                                            text = { Text(item.subject.name) },
                                            onClick = {
                                                statisticsViewModel.selectTimerSubject(item.subject.id)
                                                subjectExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (chaptersForSubject.isNotEmpty()) {
                                ExposedDropdownMenuBox(
                                    expanded = chapterExpanded,
                                    onExpandedChange = {
                                        if (!state.timer.isRunning) chapterExpanded = it
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = selectedChapter?.name ?: "—",
                                        onValueChange = {},
                                        readOnly = true,
                                        enabled = !state.timer.isRunning,
                                        label = { Text(stringResource(R.string.select_chapter)) },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = chapterExpanded)
                                        },
                                        singleLine = true,
                                        modifier = Modifier
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = chapterExpanded,
                                        onDismissRequest = { chapterExpanded = false }
                                    ) {
                                        chaptersForSubject.forEach { ch ->
                                            DropdownMenuItem(
                                                text = { Text(ch.name) },
                                                onClick = {
                                                    statisticsViewModel.selectTimerChapter(ch.id)
                                                    chapterExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when {
                            !state.timer.isRunning && !state.timer.isPaused -> {
                                Button(
                                    onClick = { statisticsViewModel.startTimer() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.start_timer))
                                }
                            }
                            state.timer.isRunning -> {
                                FilledTonalButton(
                                    onClick = { statisticsViewModel.pauseTimer() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Pause, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.pause_timer))
                                }
                                Button(
                                    onClick = {
                                        val savedMins = statisticsViewModel.stopAndSaveSession(state.subjects)
                                        val msg = if (savedMins > 0) {
                                            context.getString(R.string.timer_saved_toast, savedMins)
                                        } else {
                                            context.getString(R.string.timer_too_short)
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.stop_save_timer))
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { statisticsViewModel.resumeTimer() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.resume_timer))
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val savedMins = statisticsViewModel.stopAndSaveSession(state.subjects)
                                        val msg = if (savedMins > 0) {
                                            context.getString(R.string.timer_saved_toast, savedMins)
                                        } else {
                                            context.getString(R.string.timer_too_short)
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.stop_save_timer))
                                }
                                OutlinedButton(
                                    onClick = { statisticsViewModel.resetTimer() }
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.reset_timer))
                                }
                            }
                        }
                    }
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    StatsPeriod.entries.forEachIndexed { idx, period ->
                        val label = when (period) {
                            StatsPeriod.DAILY -> stringResource(R.string.period_daily)
                            StatsPeriod.WEEKLY -> stringResource(R.string.period_weekly)
                            StatsPeriod.MONTHLY -> stringResource(R.string.period_monthly)
                        }
                        SegmentedButton(
                            selected = state.period == period,
                            onClick = { statisticsViewModel.setPeriod(period) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudyTrackCard(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.actual_study_time),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val mins = state.actualStudyMinutes
                        val formatted = if (mins >= 60) {
                            stringResource(R.string.hours_minutes_short, mins / 60, mins % 60)
                        } else {
                            stringResource(R.string.minutes_short, mins)
                        }
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StudyTrackCard(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.tasks_completed_count),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.completedTasksCount.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                StudyTrackCard {
                    Text(
                        text = stringResource(R.string.last_7_days_chart),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    WeeklyStudyBarChart(bars = state.last7DaysBars)
                }
            }

            if (state.subjects.isNotEmpty()) {
                item {
                    StudyTrackCard {
                        Text(
                            text = stringResource(R.string.subject_progress_breakdown),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            state.subjects.forEach { swc ->
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = swc.subject.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "${swc.completedCount}/${swc.totalCount} (${swc.progressPercent}%)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    AnimatedProgressBar(
                                        progress = swc.progressFraction,
                                        color = Color(swc.subject.colorHex)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.recent_sessions),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (state.recentSessions.isEmpty()) {
                item {
                    StudyTrackCard {
                        Text(
                            text = stringResource(R.string.no_sessions_yet),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(state.recentSessions, key = { it.id }) { session ->
                    StudyTrackCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.subjectNameSnapshot,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                session.chapterNameSnapshot?.let { chName ->
                                    Text(
                                        text = chName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = DateTimeUtils.formatDateTime(session.startedAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = stringResource(R.string.minutes_short, session.durationMinutes),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
