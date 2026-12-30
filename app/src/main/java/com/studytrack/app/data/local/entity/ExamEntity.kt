package com.studytrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val examDateEpochDay: Long,
    val notes: String = "",
    val alarmEnabled: Boolean = false,
    val alarmHour: Int = 8,
    val alarmMinute: Int = 0,
    val alarmDaysBefore: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)
