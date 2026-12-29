package com.example.domain.contract

import com.example.domain.model.AppLanguage
import com.example.domain.model.AssessmentResult
import com.example.domain.model.AttemptRecord
import com.example.domain.model.BatchInfo
import com.example.domain.model.Chapter
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ExampleWord
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ItemProgress
import com.example.domain.model.LearningItem
import com.example.domain.model.SkillType
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ContentRepository {
    fun getChapters(): List<Chapter>
    fun getChapter(chapterId: String): Chapter?
    fun getBatches(): List<BatchInfo>
    fun getAllLetters(): List<LearningItem>
    fun getLetter(itemId: String): LearningItem?
    fun getLettersForBatch(batchId: Int): List<LearningItem>
    fun getContrastItems(itemId: String): List<LearningItem>
    fun getExampleWords(): List<ExampleWord>
    fun getValidationReport(): ContentValidationReport
}

data class ContentValidationReport(
    val isValid: Boolean,
    val letterCount: Int,
    val exampleWordCount: Int,
    val issues: List<String>
)

interface ProgressRepository {
    fun observeAllProgress(): Flow<Map<String, ItemProgress>>
    fun observeChapterProgress(chapterId: String): Flow<Map<String, ItemProgress>>
    fun observeRecentAttempts(limit: Int = 50): Flow<List<AttemptRecord>>
    fun observeLatestAssessment(): Flow<AssessmentResult?>
    suspend fun markLetterSeen(itemId: String, chapterId: String = "ch1_alphabet")
    suspend fun markAudioPlayed(itemId: String, chapterId: String = "ch1_alphabet")
    suspend fun markWritingCompleted(
        itemId: String,
        confidence: ConfidenceLevel? = null,
        chapterId: String = "ch1_alphabet"
    )
    suspend fun recordAttempt(
        itemId: String,
        skill: SkillType,
        exerciseKind: ExerciseKind,
        isCorrect: Boolean,
        responseTimeMillis: Long,
        confidence: ConfidenceLevel? = null,
        chapterId: String = "ch1_alphabet"
    )
    suspend fun saveAssessment(result: AssessmentResult, chapterId: String = "ch1_alphabet")
    suspend fun exportSnapshot(): ProgressBackupSnapshot
    suspend fun restoreSnapshot(snapshot: ProgressBackupSnapshot)
    suspend fun resetChapterProgress(chapterId: String)
    suspend fun resetAllProgress()
}

data class ProgressBackupSnapshot(
    val progress: List<ItemProgress>,
    val attempts: List<AttemptRecord>,
    val assessments: List<AssessmentResult>,
    val itemChapterIds: Map<String, String> = emptyMap(),
    val attemptChapterIds: List<String> = emptyList(),
    val assessmentChapterIds: List<String> = emptyList()
)

interface ReviewScheduler {
    fun computeNextReview(
        current: ItemProgress,
        isCorrect: Boolean,
        responseTimeMillis: Long,
        confidence: ConfidenceLevel?,
        nowMillis: Long
    ): Pair<Long, Long> // (nextReviewAt, intervalMillis)

    fun getDueItemIds(
        progressMap: Map<String, ItemProgress>,
        nowMillis: Long
    ): List<String>
}

interface AudioPlayer {
    val isPlayingId: StateFlow<String?>
    val audioReady: StateFlow<Boolean>
    fun playCue(assetId: String, textCue: String, slow: Boolean = false)
    fun stop()
    fun release()
}

interface VoiceRecorder {
    val isRecording: StateFlow<Boolean>
    val isPlayingRecording: StateFlow<Boolean>
    fun hasRecording(itemId: String): Boolean
    fun startRecording(itemId: String): Boolean
    fun stopRecording(): Boolean
    fun playRecording(itemId: String, onComplete: () -> Unit = {})
    fun stopPlayback()
    fun deleteRecording(itemId: String): Boolean
    fun deleteAllRecordings(): Int
    fun totalRecordingsCount(): Int
    fun release()
}

interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setAppLanguage(language: AppLanguage)
    suspend fun setShowLatinAid(show: Boolean)
    suspend fun setShowArabicAid(show: Boolean)
    suspend fun setShowIpa(show: Boolean)
    suspend fun setDefaultSlowAudio(slow: Boolean)
    suspend fun setReducedMotion(reduced: Boolean)
    suspend fun setLargeGlyphs(large: Boolean)
    suspend fun setOfflinePackDownloaded(downloaded: Boolean)
    suspend fun setIntroCompleted(completed: Boolean)
}
