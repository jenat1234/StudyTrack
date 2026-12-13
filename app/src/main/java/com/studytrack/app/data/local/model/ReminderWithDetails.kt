package com.studytrack.app.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.entity.ReminderEntity
import com.studytrack.app.data.local.entity.SubjectEntity

data class ReminderWithDetails(
    @Embedded val reminder: ReminderEntity,
    @Relation(
        parentColumn = "subjectId",
        entityColumn = "id"
    )
    val subject: SubjectEntity?,
    @Relation(
        parentColumn = "chapterId",
        entityColumn = "id"
    )
    val chapter: ChapterEntity?
)
