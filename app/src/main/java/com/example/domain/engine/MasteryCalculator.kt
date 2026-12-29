package com.example.domain.engine

import com.example.domain.model.ItemProgress
import com.example.domain.model.MasteryState

object MasteryCalculator {

    /**
     * Computes mastery across multiple skills rather than collapsing a single MCQ into "mastered".
     */
    fun calculate(progress: ItemProgress?, nowMillis: Long = System.currentTimeMillis()): MasteryState {
        if (progress == null || (!progress.seen && progress.totalAttempts == 0 && progress.writingCompletedCount == 0)) {
            return MasteryState.NEW
        }

        // Check if previously learned item is due for spaced retrieval.
        val isDue = progress.nextReviewAt > 0L && progress.nextReviewAt <= nowMillis
        if (isDue && progress.totalAttempts >= 2) {
            return MasteryState.REVIEW_DUE
        }

        val skillsPractised = buildList {
            if (progress.visualAttemptCount > 0) add(SkillTypeFlag.VISUAL)
            if (progress.soundAttemptCount > 0 || progress.audioPlayedCount > 0) add(SkillTypeFlag.SOUND)
            if (progress.writingCompletedCount > 0) add(SkillTypeFlag.WRITING)
            if (progress.recallAttemptCount > 0) add(SkillTypeFlag.RECALL)
            if (progress.discriminationAttemptCount > 0) add(SkillTypeFlag.DISCRIMINATION)
        }.size

        val accuracy = progress.recentAccuracy

        return when {
            progress.totalAttempts >= 6 &&
                accuracy >= 0.85f &&
                skillsPractised >= 3 &&
                progress.writingCompletedCount >= 1 &&
                progress.soundCorrectCount >= 1 &&
                progress.reviewIntervalMillis >= ReviewSchedulerImpl.THREE_DAYS_MS -> MasteryState.MASTERED

            progress.totalAttempts >= 4 &&
                accuracy >= 0.72f &&
                skillsPractised >= 2 -> MasteryState.FAMILIAR

            progress.totalAttempts >= 2 || progress.writingCompletedCount >= 1 -> MasteryState.PRACTISING

            else -> MasteryState.LEARNING
        }
    }

    private enum class SkillTypeFlag {
        VISUAL, SOUND, WRITING, RECALL, DISCRIMINATION
    }
}
