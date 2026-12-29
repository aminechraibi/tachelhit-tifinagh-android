package com.example.data.content

import com.example.domain.contract.ContentRepository
import com.example.domain.contract.ContentValidationReport
import com.example.domain.model.BatchInfo
import com.example.domain.model.Chapter
import com.example.domain.model.ExampleWord
import com.example.domain.model.LearningItem
import com.example.domain.validation.ContentValidator

class ContentRepositoryImpl : ContentRepository {

    private val chapters: List<Chapter> = ChapterCatalogData.chapters
    private val batches: List<BatchInfo> = TifinaghAlphabetData.batches
    private val letters: List<LearningItem> = TifinaghAlphabetData.letters
    private val exampleWords: List<ExampleWord> = TifinaghAlphabetData.exampleWords
    private val letterById: Map<String, LearningItem> = letters.associateBy { it.id }

    private val cachedValidationReport: ContentValidationReport by lazy {
        ContentValidator.validate(letters, exampleWords)
    }

    override fun getChapters(): List<Chapter> = chapters

    override fun getChapter(chapterId: String): Chapter? = chapters.find { it.id == chapterId }

    override fun getBatches(): List<BatchInfo> = batches

    override fun getAllLetters(): List<LearningItem> = letters

    override fun getLetter(itemId: String): LearningItem? = letterById[itemId]

    override fun getLettersForBatch(batchId: Int): List<LearningItem> =
        letters.filter { it.batchId == batchId }.sortedBy { it.order }

    override fun getContrastItems(itemId: String): List<LearningItem> {
        val item = letterById[itemId] ?: return emptyList()
        return item.contrastIds.mapNotNull { letterById[it] }
    }

    override fun getExampleWords(): List<ExampleWord> = exampleWords

    override fun getValidationReport(): ContentValidationReport = cachedValidationReport
}
