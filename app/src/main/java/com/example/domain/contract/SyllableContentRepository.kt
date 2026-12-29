package com.example.domain.contract

import com.example.domain.model.SyllableConsonantSpec
import com.example.domain.model.SyllableItem
import com.example.domain.model.SyllableSequence
import com.example.domain.model.SyllableValidationReport
import com.example.domain.model.SyllableVowelSpec
import com.example.domain.model.SyllableWordBridge

/**
 * Reusable content contract for syllable formation across chapters.
 * Future chapters can register their own curated syllable inventories without
 * modifying exercises, scoring, or UI composables.
 */
interface SyllableContentRepository {
    fun getVowels(chapterId: String): List<SyllableVowelSpec>
    fun getConsonants(chapterId: String): List<SyllableConsonantSpec>
    fun getSyllables(chapterId: String): List<SyllableItem>
    fun getSyllable(id: String): SyllableItem?
    fun getSyllablesForConsonant(chapterId: String, consonantLetterId: String): List<SyllableItem>
    fun combine(chapterId: String, consonantLetterId: String, vowelLetterId: String): SyllableItem?
    fun getSequences(chapterId: String): List<SyllableSequence>
    fun getWordBridges(chapterId: String): List<SyllableWordBridge>
    fun getValidationReport(chapterId: String): SyllableValidationReport
}
