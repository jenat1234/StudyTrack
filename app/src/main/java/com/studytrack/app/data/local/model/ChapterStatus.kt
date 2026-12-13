package com.studytrack.app.data.local.model

enum class ChapterStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED;

    fun next(): ChapterStatus = when (this) {
        NOT_STARTED -> IN_PROGRESS
        IN_PROGRESS -> COMPLETED
        COMPLETED -> NOT_STARTED
    }
}
