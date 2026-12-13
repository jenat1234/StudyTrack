package com.studytrack.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.app.R
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.model.ChapterStatus
import com.studytrack.app.ui.components.AnimatedProgressBar
import com.studytrack.app.ui.components.ChapterDialog
import com.studytrack.app.ui.components.ChapterStatusBadge
import com.studytrack.app.ui.components.ConfirmDeleteDialog
import com.studytrack.app.ui.components.ReminderEditorDialog
import com.studytrack.app.ui.components.StudyTrackCard
import com.studytrack.app.ui.viewmodel.RemindersViewModel
import com.studytrack.app.ui.viewmodel.SubjectsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subjectId: Long,
    subjectsViewModel: SubjectsViewModel,
    remindersViewModel: RemindersViewModel,
    onBack: () -> Unit
) {
    val allSubjects by subjectsViewModel.subjects.collectAsStateWithLifecycle()
    val subjectWithChapters by subjectsViewModel.observeSubject(subjectId)
        .collectAsStateWithLifecycle(initialValue = null)

    var showAddChapter by remember { mutableStateOf(false) }
    var editingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var deletingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var reminderForChapter by remember { mutableStateOf<ChapterEntity?>(null) }

    val subject = subjectWithChapters?.subject
    val chapters = subjectWithChapters?.sortedChapters.orEmpty()
    val accentColor = Color(subject?.colorHex ?: 0xFF1565C0L)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = subject?.name ?: stringResource(R.string.chapters_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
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
                onClick = { showAddChapter = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_chapter))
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
            subjectWithChapters?.let { swc ->
                item {
                    StudyTrackCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.chapters_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${swc.progressPercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        AnimatedProgressBar(progress = swc.progressFraction, color = accentColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${stringResource(R.string.completed_label)}: ${swc.completedCount}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${stringResource(R.string.in_progress_label)}: ${swc.inProgressCount}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${stringResource(R.string.remaining_label)}: ${swc.remainingCount}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            if (chapters.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_chapters),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                itemsIndexed(chapters, key = { _, ch -> ch.id }) { index, chapter ->
                    StudyTrackCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                ChapterStatusBadge(
                                    status = chapter.status,
                                    onClick = {
                                        subjectsViewModel.updateChapterStatus(
                                            chapter.id,
                                            chapter.status.next()
                                        )
                                    }
                                )
                            }
                            IconButton(onClick = { reminderForChapter = chapter }) {
                                Icon(
                                    imageVector = Icons.Default.AlarmAdd,
                                    contentDescription = stringResource(R.string.schedule_reminder),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { editingChapter = chapter }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.edit),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { deletingChapter = chapter }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.delete),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ChapterStatus.entries.forEach { st ->
                                    val label = when (st) {
                                        ChapterStatus.NOT_STARTED -> stringResource(R.string.status_not_started)
                                        ChapterStatus.IN_PROGRESS -> stringResource(R.string.status_in_progress)
                                        ChapterStatus.COMPLETED -> stringResource(R.string.status_completed)
                                    }
                                    FilterChip(
                                        selected = chapter.status == st,
                                        onClick = { subjectsViewModel.updateChapterStatus(chapter.id, st) },
                                        label = {
                                            Text(label, style = MaterialTheme.typography.labelSmall)
                                        }
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = { subjectsViewModel.moveChapterUp(chapters, index) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = stringResource(R.string.move_up),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { subjectsViewModel.moveChapterDown(chapters, index) },
                                    enabled = index < chapters.lastIndex,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = stringResource(R.string.move_down),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddChapter) {
        ChapterDialog(
            title = stringResource(R.string.add_chapter),
            initialSubjectId = subjectId,
            onDismiss = { showAddChapter = false },
            onConfirm = { _, name ->
                subjectsViewModel.addChapter(subjectId, name)
                showAddChapter = false
            }
        )
    }

    editingChapter?.let { chapter ->
        ChapterDialog(
            title = stringResource(R.string.edit_chapter),
            initialName = chapter.name,
            initialSubjectId = subjectId,
            onDismiss = { editingChapter = null },
            onConfirm = { _, name ->
                subjectsViewModel.updateChapter(chapter, name)
                editingChapter = null
            }
        )
    }

    deletingChapter?.let { chapter ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.delete_chapter_title),
            message = stringResource(R.string.delete_chapter_message, chapter.name),
            onDismiss = { deletingChapter = null },
            onConfirm = {
                subjectsViewModel.deleteChapter(chapter)
                deletingChapter = null
            }
        )
    }

    reminderForChapter?.let { chapter ->
        ReminderEditorDialog(
            title = stringResource(R.string.schedule_reminder),
            subjects = allSubjects,
            initialSubjectId = subjectId,
            initialChapterId = chapter.id,
            onDismiss = { reminderForChapter = null },
            onConfirm = { subId, chapId, millis, note, repeat ->
                remindersViewModel.addReminder(subId, chapId, millis, note, repeat)
                reminderForChapter = null
            }
        )
    }
}
