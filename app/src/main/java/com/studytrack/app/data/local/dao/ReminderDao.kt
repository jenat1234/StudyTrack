package com.studytrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.studytrack.app.data.local.entity.ReminderEntity
import com.studytrack.app.data.local.model.ReminderWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Transaction
    @Query("SELECT * FROM reminders ORDER BY scheduledAtMillis ASC")
    fun observeAllRemindersWithDetails(): Flow<List<ReminderWithDetails>>

    @Transaction
    @Query("SELECT * FROM reminders WHERE id = :reminderId")
    suspend fun getReminderWithDetails(reminderId: Long): ReminderWithDetails?

    @Query("SELECT * FROM reminders WHERE id = :reminderId")
    suspend fun getReminderById(reminderId: Long): ReminderEntity?

    @Query("SELECT * FROM reminders ORDER BY scheduledAtMillis ASC")
    suspend fun getAllReminders(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE isEnabled = 1 AND isCompleted = 0 AND scheduledAtMillis > :nowMillis ORDER BY scheduledAtMillis ASC")
    suspend fun getFutureEnabledReminders(nowMillis: Long): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderEntity>)

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Query("UPDATE reminders SET isEnabled = :enabled WHERE id = :reminderId")
    suspend fun setEnabled(reminderId: Long, enabled: Boolean)

    @Query("UPDATE reminders SET isCompleted = :completed, completedAtMillis = :completedAtMillis WHERE id = :reminderId")
    suspend fun setCompleted(reminderId: Long, completed: Boolean, completedAtMillis: Long?)

    @Query("UPDATE reminders SET lastNotifiedAtMillis = :notifiedAtMillis WHERE id = :reminderId")
    suspend fun markNotified(reminderId: Long, notifiedAtMillis: Long)

    @Delete
    suspend fun delete(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :reminderId")
    suspend fun deleteById(reminderId: Long)

    @Query("DELETE FROM reminders")
    suspend fun deleteAll()
}
