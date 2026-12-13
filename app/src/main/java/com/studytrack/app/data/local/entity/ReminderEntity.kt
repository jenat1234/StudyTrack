package com.studytrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.studytrack.app.data.local.model.RepeatInterval

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId"), Index("chapterId"), Index("scheduledAtMillis")]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val subjectId: Long,
    val chapterId: Long,
    val scheduledAtMillis: Long,
    val note: String = "",
    val repeatInterval: RepeatInterval = RepeatInterval.ONCE,
    val isEnabled: Boolean = true,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val lastNotifiedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
