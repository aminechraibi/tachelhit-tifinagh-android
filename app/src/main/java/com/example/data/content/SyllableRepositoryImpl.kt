package com.example.data.content

import com.example.domain.contract.SyllableContentRepository
import com.example.domain.model.SyllableConsonantSpec
import com.example.domain.model.SyllableItem
import com.example.domain.model.SyllableSequence
import com.example.domain.model.SyllableValidationReport
import com.example.domain.model.SyllableVowelSpec
import com.example.domain.model.SyllableWordBridge
import com.example.domain.validation.SyllableContentValidator

/**
 * Default offline-ready implementation of SyllableContentRepository.
 * Structured by chapterId so future chapters can register additional datasets.
 */
class SyllableRepositoryImpl : SyllableContentRepository {

    private val vowelsByChapter = mapOf(
        SyllableFormationData.CHAPTER_ID to SyllableFormationData.vowels
    )
    private val consonantsByChapter = mapOf(
        SyllableFormationData.CHAPTER_ID to SyllableFormationData.consonants
    )
    private val syllablesByChapter = mapOf(
        SyllableFormationData.CHAPTER_ID to SyllableFormationData.syllables
    )
    private val sequencesByChapter = mapOf(
        SyllableFormationData.CHAPTER_ID to SyllableFormationData.sequences
    )
    private val bridgesByChapter = mapOf(
        SyllableFormationData.CHAPTER_ID to SyllableFormationData.wordBridges
    )

    private val syllableById: Map<String, SyllableItem> =
        syllablesByChapter.values.flatten().associateBy { it.id }

    private val reportCache = mutableMapOf<String, SyllableValidationReport>()

    override fun getVowels(chapterId: String): List<SyllableVowelSpec> =
        vowelsByChapter[chapterId].orEmpty()

    override fun getConsonants(chapterId: String): List<SyllableConsonantSpec> =
        consonantsByChapter[chapterId].orEmpty()

    override fun getSyllables(chapterId: String): List<SyllableItem> =
        syllablesByChapter[chapterId].orEmpty()

    override fun getSyllable(id: String): SyllableItem? = syllableById[id]

    override fun getSyllablesForConsonant(
        chapterId: String,
        consonantLetterId: String
    ): List<SyllableItem> =
        getSyllables(chapterId).filter { it.consonantId == consonantLetterId }

    override fun combine(
        chapterId: String,
        consonantLetterId: String,
        vowelLetterId: String
    ): SyllableItem? =
        getSyllables(chapterId).firstOrNull {
            it.consonantId == consonantLetterId && it.vowelId == vowelLetterId
        }

    override fun getSequences(chapterId: String): List<SyllableSequence> =
        sequencesByChapter[chapterId].orEmpty()

    override fun getWordBridges(chapterId: String): List<SyllableWordBridge> =
        bridgesByChapter[chapterId].orEmpty()

    override fun getValidationReport(chapterId: String): SyllableValidationReport =
        reportCache.getOrPut(chapterId) {
            SyllableContentValidator.validate(
                letters = TifinaghAlphabetData.letters,
                exampleWords = TifinaghAlphabetData.exampleWords,
                vowels = getVowels(chapterId),
                consonants = getConsonants(chapterId),
                syllables = getSyllables(chapterId),
                sequences = getSequences(chapterId),
                wordBridges = getWordBridges(chapterId)
            )
        }
}
