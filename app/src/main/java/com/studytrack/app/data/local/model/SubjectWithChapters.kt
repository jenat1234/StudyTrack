package com.studytrack.app.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.entity.SubjectEntity

data class SubjectWithChapters(
    @Embedded val subject: SubjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val chapters: List<ChapterEntity>
) {
    val sortedChapters: List<ChapterEntity>
        get() = chapters.sortedWith(compareBy<ChapterEntity> { it.sortOrder }.thenBy { it.id })

    val totalCount: Int get() = chapters.size
    val completedCount: Int get() = chapters.count { it.status == ChapterStatus.COMPLETED }
    val inProgressCount: Int get() = chapters.count { it.status == ChapterStatus.IN_PROGRESS }
    val remainingCount: Int get() = chapters.count { it.status != ChapterStatus.COMPLETED }

    val progressFraction: Float
        get() = if (chapters.isEmpty()) 0f else completedCount.toFloat() / chapters.size.toFloat()

    val progressPercent: Int
        get() = (progressFraction * 100).toInt()
}
