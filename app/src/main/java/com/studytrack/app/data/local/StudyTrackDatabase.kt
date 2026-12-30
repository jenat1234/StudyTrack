package com.studytrack.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 3,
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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE reminders ADD COLUMN repeatInterval TEXT NOT NULL DEFAULT 'ONCE'"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exams ADD COLUMN alarmEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exams ADD COLUMN alarmHour INTEGER NOT NULL DEFAULT 8")
                db.execSQL("ALTER TABLE exams ADD COLUMN alarmMinute INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exams ADD COLUMN alarmDaysBefore INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): StudyTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyTrackDatabase::class.java,
                    "studytrack_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
