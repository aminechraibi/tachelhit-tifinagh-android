package com.example.domain.engine

import com.example.domain.contract.ReviewScheduler
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ItemProgress

/**
 * Adaptive spaced-repetition scheduler.
 * Intervals: same session (15m) -> 1 day -> 3 days -> 7 days -> 14 days -> 30 days.
 * Missed days never erase learner progress.
 */
class ReviewSchedulerImpl : ReviewScheduler {

    override fun computeNextReview(
        current: ItemProgress,
        isCorrect: Boolean,
        responseTimeMillis: Long,
        confidence: ConfidenceLevel?,
        nowMillis: Long
    ): Pair<Long, Long> {
        if (!isCorrect || confidence == ConfidenceLevel.UNSURE) {
            val shortInterval = if (!isCorrect) SAME_SESSION_MS else HALF_DAY_MS
            return (nowMillis + shortInterval) to shortInterval
        }

        val currentInterval = current.reviewIntervalMillis
        val fastAndConfident = responseTimeMillis in 1..4500L || confidence == ConfidenceLevel.CONFIDENT

        val nextInterval = when {
            currentInterval < ONE_DAY_MS -> ONE_DAY_MS
            currentInterval < THREE_DAYS_MS -> if (fastAndConfident) THREE_DAYS_MS else TWO_DAYS_MS
            currentInterval < SEVEN_DAYS_MS -> SEVEN_DAYS_MS
            currentInterval < FOURTEEN_DAYS_MS -> FOURTEEN_DAYS_MS
            else -> THIRTY_DAYS_MS
        }

        return (nowMillis + nextInterval) to nextInterval
    }

    override fun getDueItemIds(
        progressMap: Map<String, ItemProgress>,
        nowMillis: Long
    ): List<String> {
        return progressMap.values
            .filter { progress ->
                (progress.seen || progress.totalAttempts > 0) &&
                    progress.nextReviewAt > 0L &&
                    progress.nextReviewAt <= nowMillis
            }
            .sortedBy { it.nextReviewAt }
            .map { it.learningItemId }
    }

    companion object {
        const val SAME_SESSION_MS = 15L * 60L * 1000L
        const val HALF_DAY_MS = 12L * 60L * 60L * 1000L
        const val ONE_DAY_MS = 24L * 60L * 60L * 1000L
        const val TWO_DAYS_MS = 2L * ONE_DAY_MS
        const val THREE_DAYS_MS = 3L * ONE_DAY_MS
        const val SEVEN_DAYS_MS = 7L * ONE_DAY_MS
        const val FOURTEEN_DAYS_MS = 14L * ONE_DAY_MS
        const val THIRTY_DAYS_MS = 30L * ONE_DAY_MS
    }
}
