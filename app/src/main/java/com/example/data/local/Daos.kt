package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM item_progress")
    fun observeAllProgress(): Flow<List<ItemProgressEntity>>

    @Query("SELECT * FROM item_progress WHERE chapterId = :chapterId")
    fun observeChapterProgress(chapterId: String): Flow<List<ItemProgressEntity>>

    @Query("SELECT * FROM item_progress")
    suspend fun getAllProgressSnapshot(): List<ItemProgressEntity>

    @Query("SELECT * FROM item_progress WHERE learningItemId = :itemId LIMIT 1")
    suspend fun getProgress(itemId: String): ItemProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: ItemProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<ItemProgressEntity>)

    @Query("DELETE FROM item_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM item_progress WHERE chapterId = :chapterId")
    suspend fun clearChapterProgress(chapterId: String)
}

@Dao
interface AttemptDao {
    @Query("SELECT * FROM attempts ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentAttempts(limit: Int): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempts WHERE chapterId = :chapterId ORDER BY timestamp DESC LIMIT :limit")
    fun observeChapterAttempts(chapterId: String, limit: Int): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempts ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getAllAttemptsSnapshot(limit: Int = 500): List<AttemptEntity>

    @Insert
    suspend fun insertAttempt(entity: AttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<AttemptEntity>)

    @Query("DELETE FROM attempts")
    suspend fun clearAttempts()

    @Query("DELETE FROM attempts WHERE chapterId = :chapterId")
    suspend fun clearChapterAttempts(chapterId: String)
}

@Dao
interface AssessmentDao {
    @Query("SELECT * FROM assessments ORDER BY timestamp DESC LIMIT 1")
    fun observeLatestAssessment(): Flow<AssessmentEntity?>

    @Query("SELECT * FROM assessments WHERE chapterId = :chapterId ORDER BY timestamp DESC LIMIT 1")
    fun observeLatestChapterAssessment(chapterId: String): Flow<AssessmentEntity?>

    @Query("SELECT * FROM assessments ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getAllAssessmentsSnapshot(limit: Int = 50): List<AssessmentEntity>

    @Insert
    suspend fun insertAssessment(entity: AssessmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<AssessmentEntity>)

    @Query("DELETE FROM assessments")
    suspend fun clearAssessments()

    @Query("DELETE FROM assessments WHERE chapterId = :chapterId")
    suspend fun clearChapterAssessments(chapterId: String)
}
