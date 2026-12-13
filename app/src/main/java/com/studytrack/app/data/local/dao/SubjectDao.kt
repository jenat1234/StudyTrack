package com.studytrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.studytrack.app.data.local.entity.SubjectEntity
import com.studytrack.app.data.local.model.SubjectWithChapters
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Transaction
    @Query("SELECT * FROM subjects ORDER BY createdAtMillis ASC, id ASC")
    fun observeSubjectsWithChapters(): Flow<List<SubjectWithChapters>>

    @Transaction
    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    fun observeSubjectWithChapters(subjectId: Long): Flow<SubjectWithChapters?>

    @Query("SELECT * FROM subjects ORDER BY createdAtMillis ASC, id ASC")
    suspend fun getAllSubjects(): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    suspend fun getSubjectById(subjectId: Long): SubjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subjects: List<SubjectEntity>)

    @Update
    suspend fun update(subject: SubjectEntity)

    @Delete
    suspend fun delete(subject: SubjectEntity)

    @Query("DELETE FROM subjects")
    suspend fun deleteAll()
}
