package com.studytrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.model.ChapterStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId ORDER BY sortOrder ASC, id ASC")
    fun observeChaptersForSubject(subjectId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId ORDER BY sortOrder ASC, id ASC")
    suspend fun getChaptersForSubject(subjectId: Long): List<ChapterEntity>

    @Query("SELECT * FROM chapters ORDER BY subjectId ASC, sortOrder ASC, id ASC")
    suspend fun getAllChapters(): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    suspend fun getChapterById(chapterId: Long): ChapterEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM chapters WHERE subjectId = :subjectId")
    suspend fun getNextSortOrder(subjectId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chapter: ChapterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chapters: List<ChapterEntity>)

    @Update
    suspend fun update(chapter: ChapterEntity)

    @Update
    suspend fun updateAll(chapters: List<ChapterEntity>)

    @Query("UPDATE chapters SET status = :status WHERE id = :chapterId")
    suspend fun updateStatus(chapterId: Long, status: ChapterStatus)

    @Delete
    suspend fun delete(chapter: ChapterEntity)

    @Query("DELETE FROM chapters")
    suspend fun deleteAll()
}
