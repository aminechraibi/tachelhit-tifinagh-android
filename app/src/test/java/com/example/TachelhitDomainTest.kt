package com.example

import com.example.data.content.ContentRepositoryImpl
import com.example.domain.engine.ExerciseGenerator
import com.example.domain.engine.MasteryCalculator
import com.example.domain.engine.ReviewSchedulerImpl
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ItemProgress
import com.example.domain.model.MasteryState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TachelhitDomainTest {

    private val contentRepo = ContentRepositoryImpl()
    private val scheduler = ReviewSchedulerImpl()

    @Test
    fun alphabetCatalogContains33ValidIrcamLetters() {
        val report = contentRepo.getValidationReport()
        assertTrue("Expected valid content report, issues: ${report.issues}", report.isValid)
        assertEquals(33, report.letterCount)
        assertTrue(report.exampleWordCount >= 10)
    }

    @Test
    fun masteryCalculatorDoesNotMarkMasteredAfterOneCorrectMcq() {
        val singleAttempt = ItemProgress(
            learningItemId = "tif_ya",
            seen = true,
            visualAttemptCount = 1,
            visualCorrectCount = 1
        )
        assertEquals(MasteryState.LEARNING, MasteryCalculator.calculate(singleAttempt))
    }

    @Test
    fun masteryCalculatorMarksMasteredAcrossMultipleSkills() {
        val now = 1_000_000_000L
        val strong = ItemProgress(
            learningItemId = "tif_ya",
            seen = true,
            audioPlayedCount = 2,
            soundAttemptCount = 2,
            soundCorrectCount = 2,
            visualAttemptCount = 3,
            visualCorrectCount = 3,
            writingCompletedCount = 1,
            recallAttemptCount = 2,
            recallCorrectCount = 2,
            nextReviewAt = now + ReviewSchedulerImpl.SEVEN_DAYS_MS,
            reviewIntervalMillis = ReviewSchedulerImpl.SEVEN_DAYS_MS
        )
        assertEquals(MasteryState.MASTERED, MasteryCalculator.calculate(strong, now))
    }

    @Test
    fun schedulerBringsIncorrectAnswersBackSooner() {
        val now = 1_000_000_000L
        val base = ItemProgress("tif_ya", reviewIntervalMillis = ReviewSchedulerImpl.THREE_DAYS_MS)
        val (_, wrongInterval) = scheduler.computeNextReview(
            current = base,
            isCorrect = false,
            responseTimeMillis = 3000L,
            confidence = null,
            nowMillis = now
        )
        assertEquals(ReviewSchedulerImpl.SAME_SESSION_MS, wrongInterval)

        val (_, rightInterval) = scheduler.computeNextReview(
            current = base,
            isCorrect = true,
            responseTimeMillis = 2000L,
            confidence = ConfidenceLevel.CONFIDENT,
            nowMillis = now
        )
        assertEquals(ReviewSchedulerImpl.SEVEN_DAYS_MS, rightInterval)
    }

    @Test
    fun exerciseGeneratorBuildsUnambiguousPrompts() {
        val all = contentRepo.getAllLetters()
        val words = contentRepo.getExampleWords()
        val prompts = ExerciseGenerator.generateSession(
            kind = ExerciseKind.MIXED_CHALLENGE,
            pool = all.take(5),
            allLetters = all,
            exampleWords = words,
            count = 6,
            seed = 42
        )
        assertEquals(6, prompts.size)
        prompts.forEach { p ->
            assertTrue("Prompt ${p.kind} must have options or special payload", p.options.isNotEmpty())
        }
    }
}
