package com.studytrack.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.studytrack.app.data.local.dao.ChapterDao
import com.studytrack.app.data.local.dao.ExamDao
import com.studytrack.app.data.local.dao.ReminderDao
import com.studytrack.app.data.local.dao.StudySessionDao
import com.studytrack.app.data.local.dao.SubjectDao
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.entity.ExamEntity
import com.studytrack.app.data.local.entity.ReminderEntity
import com.studytrack.app.data.local.entity.StudySessionEntity
import com.studytrack.app.data.local.entity.SubjectEntity

@Database(
    entities = [
        SubjectEntity::class,
        ChapterEntity::class,
        ReminderEntity::class,
        StudySessionEntity::class,
        ExamEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class StudyTrackDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun reminderDao(): ReminderDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun examDao(): ExamDao

    companion object {
        @Volatile
        private var INSTANCE: StudyTrackDatabase? = null

        fun getInstance(context: Context): StudyTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyTrackDatabase::class.java,
                    "studytrack_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
