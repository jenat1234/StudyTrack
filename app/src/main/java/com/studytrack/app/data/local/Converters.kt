package com.studytrack.app.data.local

import androidx.room.TypeConverter
import com.studytrack.app.data.local.model.ChapterStatus
import com.studytrack.app.data.local.model.RepeatInterval

class Converters {
    @TypeConverter
    fun fromChapterStatus(status: ChapterStatus): String = status.name

    @TypeConverter
    fun toChapterStatus(value: String): ChapterStatus =
        runCatching { ChapterStatus.valueOf(value) }.getOrDefault(ChapterStatus.NOT_STARTED)

    @TypeConverter
    fun fromRepeatInterval(interval: RepeatInterval): String = interval.name

    @TypeConverter
    fun toRepeatInterval(value: String): RepeatInterval =
        runCatching { RepeatInterval.valueOf(value) }.getOrDefault(RepeatInterval.ONCE)
}
