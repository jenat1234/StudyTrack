package com.studytrack.app.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.app.R
import com.studytrack.app.alarm.AlarmScheduler
import com.studytrack.app.alarm.NotificationHelper
import com.studytrack.app.ui.components.AnimatedProgressBar
import com.studytrack.app.ui.components.ChapterDialog
import com.studytrack.app.ui.components.PermissionBannerCard
import com.studytrack.app.ui.components.ReminderEditorDialog
import com.studytrack.app.ui.components.StudyTrackCard
import com.studytrack.app.ui.components.SubjectDialog
import com.studytrack.app.ui.theme.StatusInProgressColor
import com.studytrack.app.ui.viewmodel.HomeViewModel
import com.studytrack.app.ui.viewmodel.RemindersViewModel
import com.studytrack.app.ui.viewmodel.SubjectsViewModel
import com.studytrack.app.util.DateTimeUtils
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    subjectsViewModel: SubjectsViewModel,
    remindersViewModel: RemindersViewModel,
    onOpenSettings: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenReminders: () -> Unit
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var hasNotificationPerm by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    val alarmScheduler = remember { AlarmScheduler(context) }
    var canExactAlarm by remember { mutableStateOf(alarmScheduler.canScheduleExactAlarms()) }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPerm = granted
    }

    var showAddSubject by remember { mutableStateOf(false) }
    var showAddChapter by remember { mutableStateOf(false) }
    var showAddReminder by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = DateTimeUtils.formatFullDate(DateTimeUtils.today()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.nav_settings)
                        )
                    }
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
            if (!hasNotificationPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    PermissionBannerCard(
                        title = stringResource(R.string.permission_notification_title),
                        description = stringResource(R.string.permission_notification_desc),
                        actionLabel = stringResource(R.string.grant_permission),
                        onActionClick = {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    )
                }
            }

            if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                item {
                    PermissionBannerCard(
                        title = stringResource(R.string.permission_exact_alarm_title),
                        description = stringResource(R.string.permission_exact_alarm_desc),
                        actionLabel = stringResource(R.string.open_settings),
                        onActionClick = {
                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                            context.startActivity(intent)
                            canExactAlarm = alarmScheduler.canScheduleExactAlarms()
                        }
                    )
                }
            }

            // Daily Study Goal & Streak Card
            item {
                StudyTrackCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.daily_goal_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(
                                    R.string.daily_goal_progress,
                                    state.todayStudyMinutes,
                                    state.dailyGoalMinutes
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = StatusInProgressColor.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = StatusInProgressColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.study_streak_badge, state.studyStreakDays),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusInProgressColor
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val goalProgress = if (state.dailyGoalMinutes <= 0) 0f
                    else state.todayStudyMinutes.toFloat() / state.dailyGoalMinutes.toFloat()
                    AnimatedProgressBar(progress = goalProgress)
                }
            }

            // Overall Study Progress
            item {
                StudyTrackCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.overall_progress),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${(state.overallProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedProgressBar(progress = state.overallProgress)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(
                            R.string.chapters_completed_summary,
                            state.completedChapters,
                            state.totalChapters
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Nearest Exam Countdown (Gradient Hero Card)
            item {
                val gradientBrush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary
                    )
                )
                Card(
                    onClick = onOpenExams,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(gradientBrush)
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.nearest_exam),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                            val exam = state.nearestExam
                            val daysLeft = state.nearestExamDaysLeft
                            if (exam != null && daysLeft != null) {
                                Text(
                                    text = exam.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = DateTimeUtils.formatMediumDate(LocalDate.ofEpochDay(exam.examDateEpochDay)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.no_exams_scheduled),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        if (state.nearestExamDaysLeft != null) {
                            val days = state.nearestExamDaysLeft!!
                            val badgeText = when {
                                days == 0L -> stringResource(R.string.exam_today)
                                days == 1L -> stringResource(R.string.one_day_left)
                                else -> stringResource(R.string.days_left, days)
                            }
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            // Quick Actions (No Truncation)
            item {
                Text(
                    text = stringResource(R.string.quick_actions),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Default.Book,
                        label = stringResource(R.string.quick_subject),
                        enabled = true,
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        onClick = { showAddSubject = true }
                    )
                    QuickActionTile(
                        icon = Icons.Default.MenuBook,
                        label = stringResource(R.string.quick_chapter),
                        enabled = state.subjects.isNotEmpty(),
                        isPrimary = false,
                        modifier = Modifier.weight(1f),
                        onClick = { showAddChapter = true }
                    )
                    QuickActionTile(
                        icon = Icons.Default.AlarmAdd,
                        label = stringResource(R.string.quick_reminder),
                        enabled = state.subjects.any { it.chapters.isNotEmpty() },
                        isPrimary = true,
                        modifier = Modifier.weight(1f),
                        onClick = { showAddReminder = true }
                    )
                }
            }

            // Today's Study Reminders
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.todays_reminders),
                        style = MaterialTheme.typography.titleMedium
                    )
                    FilledTonalButton(
                        onClick = onOpenReminders,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(stringResource(R.string.nav_reminders), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (state.todaysReminders.isEmpty()) {
                item {
                    StudyTrackCard {
                        Text(
                            text = stringResource(R.string.no_reminders_today),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(state.todaysReminders, key = { "today_${it.reminder.id}" }) { item ->
                    StudyTrackCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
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
                                Text(
                                    text = DateTimeUtils.formatTime(item.reminder.scheduledAtMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    homeViewModel.markReminderCompleted(item.reminder, true)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircleOutline,
                                    contentDescription = stringResource(R.string.mark_completed),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Upcoming Study Tasks
            item {
                Text(
                    text = stringResource(R.string.upcoming_tasks),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (state.upcomingReminders.isEmpty()) {
                item {
                    StudyTrackCard {
                        Text(
                            text = stringResource(R.string.no_upcoming_tasks),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(state.upcomingReminders, key = { "upcoming_${it.reminder.id}" }) { item ->
                    StudyTrackCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(item.subject?.colorHex ?: 0xFF1565C0L))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.subject?.name ?: ""} • ${item.chapter?.name ?: ""}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = DateTimeUtils.formatDateTime(item.reminder.scheduledAtMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSubject) {
        SubjectDialog(
            title = stringResource(R.string.add_subject),
            onDismiss = { showAddSubject = false },
            onConfirm = { name, colorHex ->
                subjectsViewModel.addSubject(name, colorHex)
                showAddSubject = false
            }
        )
    }

    if (showAddChapter) {
        ChapterDialog(
            title = stringResource(R.string.add_chapter),
            subjects = state.subjects,
            onDismiss = { showAddChapter = false },
            onConfirm = { subjectId, name ->
                subjectsViewModel.addChapter(subjectId, name)
                showAddChapter = false
            }
        )
    }

    if (showAddReminder) {
        ReminderEditorDialog(
            title = stringResource(R.string.add_reminder),
            subjects = state.subjects,
            onDismiss = { showAddReminder = false },
            onConfirm = { subjectId, chapterId, millis, note, repeat ->
                remindersViewModel.addReminder(subjectId, chapterId, millis, note, repeat)
                showAddReminder = false
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    isPrimary: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        isPrimary -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fgColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        isPrimary -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fgColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                color = fgColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
