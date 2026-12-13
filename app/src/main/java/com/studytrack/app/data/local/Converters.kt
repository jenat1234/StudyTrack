package com.studytrack.app.data.local

import androidx.room.TypeConverter
import com.studytrack.app.data.local.model.ChapterStatus

class Converters {
    @TypeConverter
    fun fromChapterStatus(status: ChapterStatus): String = status.name

    @TypeConverter
    fun toChapterStatus(value: String): ChapterStatus =
        runCatching { ChapterStatus.valueOf(value) }.getOrDefault(ChapterStatus.NOT_STARTED)
}
