package com.studytrack.app

import android.app.Application
import com.studytrack.app.alarm.AlarmScheduler
import com.studytrack.app.alarm.NotificationHelper
import com.studytrack.app.data.backup.BackupManager
import com.studytrack.app.data.local.StudyTrackDatabase
import com.studytrack.app.data.preferences.UserPreferences
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.worker.ReminderReconcileWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class StudyTrackApplication : Application() {

    lateinit var database: StudyTrackDatabase
        private set
    lateinit var alarmScheduler: AlarmScheduler
        private set
    lateinit var userPreferences: UserPreferences
        private set
    lateinit var repository: StudyRepository
        private set
    lateinit var backupManager: BackupManager
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = StudyTrackDatabase.getInstance(this)
        alarmScheduler = AlarmScheduler(this)
        userPreferences = UserPreferences(this)
        repository = StudyRepository(database, alarmScheduler)
        backupManager = BackupManager(this, database, alarmScheduler)

        NotificationHelper.createNotificationChannel(this)
        ReminderReconcileWorker.schedulePeriodic(this)

        if (!userPreferences.isHscScienceSeededV120()) {
            appScope.launch {
                runCatching {
                    repository.seedHscScienceCurriculum()
                    userPreferences.setHscScienceSeededV120(true)
                }
            }
        }
    }
}
