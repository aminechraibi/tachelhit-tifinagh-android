package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "item_progress",
    indices = [Index(value = ["chapterId"])]
)
data class ItemProgressEntity(
    @PrimaryKey val learningItemId: String,
    val chapterId: String = "ch1_alphabet",
    val seen: Boolean = false,
    val audioPlayedCount: Int = 0,
    val soundCorrectCount: Int = 0,
    val soundAttemptCount: Int = 0,
    val visualCorrectCount: Int = 0,
    val visualAttemptCount: Int = 0,
    val writingCompletedCount: Int = 0,
    val recallCorrectCount: Int = 0,
    val recallAttemptCount: Int = 0,
    val discriminationCorrectCount: Int = 0,
    val discriminationAttemptCount: Int = 0,
    val wordReadingCorrectCount: Int = 0,
    val wordReadingAttemptCount: Int = 0,
    val lastReviewedAt: Long = 0L,
    val nextReviewAt: Long = 0L,
    val reviewIntervalMillis: Long = 0L,
    val lastConfidence: String? = null,
    val contentVersionSeen: Int = 1
)

@Entity(
    tableName = "attempts",
    indices = [Index(value = ["chapterId"]), Index(value = ["timestamp"])]
)
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val chapterId: String = "ch1_alphabet",
    val learningItemId: String,
    val skill: String,
    val exerciseKind: String,
    val isCorrect: Boolean,
    val responseTimeMillis: Long,
    val confidence: String? = null,
    val timestamp: Long
)

@Entity(
    tableName = "assessments",
    indices = [Index(value = ["chapterId"]), Index(value = ["timestamp"])]
)
data class AssessmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val chapterId: String = "ch1_alphabet",
    val timestamp: Long,
    val totalQuestions: Int,
    val correctQuestions: Int,
    val skillBreakdownEncoded: String,
    val weakLetterIdsEncoded: String
)
