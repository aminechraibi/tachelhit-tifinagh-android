package com.example.data.local

import androidx.room.withTransaction
import com.example.domain.contract.ProgressBackupSnapshot
import com.example.domain.contract.ProgressRepository
import com.example.domain.contract.ReviewScheduler
import com.example.domain.model.AssessmentResult
import com.example.domain.model.AttemptRecord
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ItemProgress
import com.example.domain.model.SkillSummary
import com.example.domain.model.SkillType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressRepositoryImpl(
    private val database: AppDatabase,
    private val progressDao: ProgressDao,
    private val attemptDao: AttemptDao,
    private val assessmentDao: AssessmentDao,
    private val reviewScheduler: ReviewScheduler
) : ProgressRepository {

    override fun observeAllProgress(): Flow<Map<String, ItemProgress>> =
        progressDao.observeAllProgress().map { list ->
            list.associate { it.learningItemId to it.toDomain() }
        }

    override fun observeChapterProgress(chapterId: String): Flow<Map<String, ItemProgress>> =
        progressDao.observeChapterProgress(chapterId).map { list ->
            list.associate { it.learningItemId to it.toDomain() }
        }

    override fun observeRecentAttempts(limit: Int): Flow<List<AttemptRecord>> =
        attemptDao.observeRecentAttempts(limit).map { list -> list.map { it.toDomain() } }

    override fun observeLatestAssessment(): Flow<AssessmentResult?> =
        assessmentDao.observeLatestAssessment().map { it?.toDomain() }

    override suspend fun markLetterSeen(itemId: String, chapterId: String) {
        val current = progressDao.getProgress(itemId)?.toDomain() ?: ItemProgress(itemId)
        val now = System.currentTimeMillis()
        val updated = current.copy(
            seen = true,
            lastReviewedAt = if (current.lastReviewedAt == 0L) now else current.lastReviewedAt
        )
        progressDao.upsertProgress(updated.toEntity(chapterId))
    }

    override suspend fun markAudioPlayed(itemId: String, chapterId: String) {
        val current = progressDao.getProgress(itemId)?.toDomain() ?: ItemProgress(itemId)
        progressDao.upsertProgress(
            current.copy(
                seen = true,
                audioPlayedCount = current.audioPlayedCount + 1
            ).toEntity(chapterId)
        )
    }

    override suspend fun markWritingCompleted(
        itemId: String,
        confidence: ConfidenceLevel?,
        chapterId: String
    ) {
        val current = progressDao.getProgress(itemId)?.toDomain() ?: ItemProgress(itemId)
        val now = System.currentTimeMillis()
        val (nextReview, interval) = reviewScheduler.computeNextReview(
            current = current,
            isCorrect = confidence != ConfidenceLevel.UNSURE,
            responseTimeMillis = 3000L,
            confidence = confidence ?: ConfidenceLevel.OK,
            nowMillis = now
        )
        database.withTransaction {
            progressDao.upsertProgress(
                current.copy(
                    seen = true,
                    writingCompletedCount = current.writingCompletedCount + 1,
                    lastReviewedAt = now,
                    nextReviewAt = maxOf(current.nextReviewAt, nextReview),
                    reviewIntervalMillis = maxOf(current.reviewIntervalMillis, interval),
                    lastConfidence = confidence ?: current.lastConfidence
                ).toEntity(chapterId)
            )
            attemptDao.insertAttempt(
                AttemptEntity(
                    chapterId = chapterId,
                    learningItemId = itemId,
                    skill = SkillType.WRITING.name,
                    exerciseKind = ExerciseKind.WRITE_FROM_MEMORY.name,
                    isCorrect = confidence != ConfidenceLevel.UNSURE,
                    responseTimeMillis = 0L,
                    confidence = confidence?.name,
                    timestamp = now
                )
            )
        }
    }

    override suspend fun recordAttempt(
        itemId: String,
        skill: SkillType,
        exerciseKind: ExerciseKind,
        isCorrect: Boolean,
        responseTimeMillis: Long,
        confidence: ConfidenceLevel?,
        chapterId: String
    ) {
        val now = System.currentTimeMillis()
        val current = progressDao.getProgress(itemId)?.toDomain() ?: ItemProgress(itemId)
        val (nextReview, interval) = reviewScheduler.computeNextReview(
            current = current,
            isCorrect = isCorrect,
            responseTimeMillis = responseTimeMillis,
            confidence = confidence,
            nowMillis = now
        )
        val inc = if (isCorrect) 1 else 0
        val updated = when (skill) {
            SkillType.VISUAL_RECOGNITION -> current.copy(
                visualAttemptCount = current.visualAttemptCount + 1,
                visualCorrectCount = current.visualCorrectCount + inc
            )
            SkillType.SOUND_ASSOCIATION -> current.copy(
                soundAttemptCount = current.soundAttemptCount + 1,
                soundCorrectCount = current.soundCorrectCount + inc
            )
            SkillType.DISCRIMINATION -> current.copy(
                discriminationAttemptCount = current.discriminationAttemptCount + 1,
                discriminationCorrectCount = current.discriminationCorrectCount + inc
            )
            SkillType.ACTIVE_RECALL -> current.copy(
                recallAttemptCount = current.recallAttemptCount + 1,
                recallCorrectCount = current.recallCorrectCount + inc
            )
            SkillType.WORD_READING -> current.copy(
                wordReadingAttemptCount = current.wordReadingAttemptCount + 1,
                wordReadingCorrectCount = current.wordReadingCorrectCount + inc
            )
            SkillType.WRITING -> current.copy(
                writingCompletedCount = current.writingCompletedCount + inc
            )
        }.copy(
            seen = true,
            lastReviewedAt = now,
            nextReviewAt = nextReview,
            reviewIntervalMillis = interval,
            lastConfidence = confidence ?: current.lastConfidence
        )
        database.withTransaction {
            progressDao.upsertProgress(updated.toEntity(chapterId))
            attemptDao.insertAttempt(
                AttemptEntity(
                    chapterId = chapterId,
                    learningItemId = itemId,
                    skill = skill.name,
                    exerciseKind = exerciseKind.name,
                    isCorrect = isCorrect,
                    responseTimeMillis = responseTimeMillis,
                    confidence = confidence?.name,
                    timestamp = now
                )
            )
        }
    }

    override suspend fun saveAssessment(result: AssessmentResult, chapterId: String) {
        val breakdownEncoded = result.skillBreakdown.joinToString(";") {
            "${it.skill.name}:${it.attempts}:${it.correct}"
        }
        val weakEncoded = result.weakLetterIds.joinToString(",")
        assessmentDao.insertAssessment(
            AssessmentEntity(
                chapterId = chapterId,
                timestamp = result.timestamp,
                totalQuestions = result.totalQuestions,
                correctQuestions = result.correctQuestions,
                skillBreakdownEncoded = breakdownEncoded,
                weakLetterIdsEncoded = weakEncoded
            )
        )
    }

    override suspend fun exportSnapshot(): ProgressBackupSnapshot {
        val progressEntities = progressDao.getAllProgressSnapshot()
        val attemptEntities = attemptDao.getAllAttemptsSnapshot(limit = 500)
        val assessmentEntities = assessmentDao.getAllAssessmentsSnapshot(limit = 50)
        return ProgressBackupSnapshot(
            progress = progressEntities.map { it.toDomain() },
            attempts = attemptEntities.map { it.toDomain() },
            assessments = assessmentEntities.map { it.toDomain() },
            itemChapterIds = progressEntities.associate { it.learningItemId to it.chapterId },
            attemptChapterIds = attemptEntities.map { it.chapterId },
            assessmentChapterIds = assessmentEntities.map { it.chapterId }
        )
    }

    override suspend fun restoreSnapshot(snapshot: ProgressBackupSnapshot) {
        database.withTransaction {
            progressDao.clearProgress()
            attemptDao.clearAttempts()
            assessmentDao.clearAssessments()

            progressDao.upsertAll(
                snapshot.progress.map { item ->
                    item.toEntity(snapshot.itemChapterIds[item.learningItemId] ?: "ch1_alphabet")
                }
            )
            attemptDao.insertAll(
                snapshot.attempts.mapIndexed { idx, attempt ->
                    AttemptEntity(
                        chapterId = snapshot.attemptChapterIds.getOrElse(idx) { "ch1_alphabet" },
                        learningItemId = attempt.learningItemId,
                        skill = attempt.skill.name,
                        exerciseKind = attempt.exerciseKind.name,
                        isCorrect = attempt.isCorrect,
                        responseTimeMillis = attempt.responseTimeMillis,
                        confidence = attempt.confidence?.name,
                        timestamp = attempt.timestamp
                    )
                }
            )
            assessmentDao.insertAll(
                snapshot.assessments.mapIndexed { idx, assessment ->
                    AssessmentEntity(
                        chapterId = snapshot.assessmentChapterIds.getOrElse(idx) { "ch1_alphabet" },
                        timestamp = assessment.timestamp,
                        totalQuestions = assessment.totalQuestions,
                        correctQuestions = assessment.correctQuestions,
                        skillBreakdownEncoded = assessment.skillBreakdown.joinToString(";") {
                            "${it.skill.name}:${it.attempts}:${it.correct}"
                        },
                        weakLetterIdsEncoded = assessment.weakLetterIds.joinToString(",")
                    )
                }
            )
        }
    }

    override suspend fun resetChapterProgress(chapterId: String) {
        database.withTransaction {
            progressDao.clearChapterProgress(chapterId)
            attemptDao.clearChapterAttempts(chapterId)
            assessmentDao.clearChapterAssessments(chapterId)
        }
    }

    override suspend fun resetAllProgress() {
        database.withTransaction {
            progressDao.clearProgress()
            attemptDao.clearAttempts()
            assessmentDao.clearAssessments()
        }
    }

    private fun ItemProgressEntity.toDomain() = ItemProgress(
        learningItemId = learningItemId,
        seen = seen,
        audioPlayedCount = audioPlayedCount,
        soundCorrectCount = soundCorrectCount,
        soundAttemptCount = soundAttemptCount,
        visualCorrectCount = visualCorrectCount,
        visualAttemptCount = visualAttemptCount,
        writingCompletedCount = writingCompletedCount,
        recallCorrectCount = recallCorrectCount,
        recallAttemptCount = recallAttemptCount,
        discriminationCorrectCount = discriminationCorrectCount,
        discriminationAttemptCount = discriminationAttemptCount,
        wordReadingCorrectCount = wordReadingCorrectCount,
        wordReadingAttemptCount = wordReadingAttemptCount,
        lastReviewedAt = lastReviewedAt,
        nextReviewAt = nextReviewAt,
        reviewIntervalMillis = reviewIntervalMillis,
        lastConfidence = lastConfidence?.let { runCatching { ConfidenceLevel.valueOf(it) }.getOrNull() },
        contentVersionSeen = contentVersionSeen
    )

    private fun ItemProgress.toEntity(chapterId: String) = ItemProgressEntity(
        learningItemId = learningItemId,
        chapterId = chapterId,
        seen = seen,
        audioPlayedCount = audioPlayedCount,
        soundCorrectCount = soundCorrectCount,
        soundAttemptCount = soundAttemptCount,
        visualCorrectCount = visualCorrectCount,
        visualAttemptCount = visualAttemptCount,
        writingCompletedCount = writingCompletedCount,
        recallCorrectCount = recallCorrectCount,
        recallAttemptCount = recallAttemptCount,
        discriminationCorrectCount = discriminationCorrectCount,
        discriminationAttemptCount = discriminationAttemptCount,
        wordReadingCorrectCount = wordReadingCorrectCount,
        wordReadingAttemptCount = wordReadingAttemptCount,
        lastReviewedAt = lastReviewedAt,
        nextReviewAt = nextReviewAt,
        reviewIntervalMillis = reviewIntervalMillis,
        lastConfidence = lastConfidence?.name,
        contentVersionSeen = contentVersionSeen
    )

    private fun AttemptEntity.toDomain() = AttemptRecord(
        id = id,
        learningItemId = learningItemId,
        skill = runCatching { SkillType.valueOf(skill) }.getOrDefault(SkillType.VISUAL_RECOGNITION),
        exerciseKind = runCatching { ExerciseKind.valueOf(exerciseKind) }.getOrDefault(ExerciseKind.FIND_THE_LETTER),
        isCorrect = isCorrect,
        responseTimeMillis = responseTimeMillis,
        confidence = confidence?.let { runCatching { ConfidenceLevel.valueOf(it) }.getOrNull() },
        timestamp = timestamp
    )

    private fun AssessmentEntity.toDomain(): AssessmentResult {
        val breakdown = if (skillBreakdownEncoded.isBlank()) {
            emptyList()
        } else {
            skillBreakdownEncoded.split(";").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 3) {
                    val skill = runCatching { SkillType.valueOf(parts[0]) }.getOrNull()
                    val attempts = parts[1].toIntOrNull()
                    val correct = parts[2].toIntOrNull()
                    if (skill != null && attempts != null && correct != null) {
                        SkillSummary(skill, attempts, correct)
                    } else null
                } else null
            }
        }
        val weak = if (weakLetterIdsEncoded.isBlank()) emptyList() else weakLetterIdsEncoded.split(",")
        return AssessmentResult(
            timestamp = timestamp,
            totalQuestions = totalQuestions,
            correctQuestions = correctQuestions,
            skillBreakdown = breakdown,
            weakLetterIds = weak
        )
    }
}
