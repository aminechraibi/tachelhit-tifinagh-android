package com.example.domain.validation

import com.example.domain.model.ExampleWord
import com.example.domain.model.LearningItem
import com.example.domain.model.SyllableConsonantSpec
import com.example.domain.model.SyllableItem
import com.example.domain.model.SyllableSequence
import com.example.domain.model.SyllableValidationReport
import com.example.domain.model.SyllableVowelSpec
import com.example.domain.model.SyllableWordBridge

/**
 * Verifies orthographic integrity, reference consistency, and transparency
 * metadata for any chapter's syllable formation inventory.
 */
object SyllableContentValidator {

    fun validate(
        letters: List<LearningItem>,
        exampleWords: List<ExampleWord>,
        vowels: List<SyllableVowelSpec>,
        consonants: List<SyllableConsonantSpec>,
        syllables: List<SyllableItem>,
        sequences: List<SyllableSequence>,
        wordBridges: List<SyllableWordBridge>
    ): SyllableValidationReport {
        val issues = mutableListOf<String>()
        val letterById = letters.associateBy { it.id }
        val wordIds = exampleWords.map { it.id }.toSet()
        val vowelById = vowels.associateBy { it.letterId }
        val consonantById = consonants.associateBy { it.letterId }

        val seenVowels = mutableSetOf<String>()
        vowels.forEach { v ->
            if (!seenVowels.add(v.letterId)) issues.add("Duplicate vowel: ${v.letterId}")
            val letter = letterById[v.letterId]
            if (letter == null) issues.add("Vowel '${v.letterId}' missing from alphabet")
            else if (letter.glyph != v.glyph) issues.add("Vowel glyph mismatch for '${v.letterId}'")
        }

        val seenConsonants = mutableSetOf<String>()
        consonants.forEach { c ->
            if (!seenConsonants.add(c.letterId)) issues.add("Duplicate consonant: ${c.letterId}")
            val letter = letterById[c.letterId]
            if (letter == null) issues.add("Consonant '${c.letterId}' missing from alphabet")
            else if (letter.glyph != c.glyph) issues.add("Consonant glyph mismatch for '${c.letterId}'")
            c.availableVowelIds.forEach { vid ->
                val v = vowelById[vid]
                if (v == null) issues.add("Consonant '${c.letterId}' references missing vowel '$vid'")
                else if (!v.isFullCombiningVowel) {
                    issues.add("Consonant '${c.letterId}' should not blindly combine with non-full vowel '$vid'")
                }
            }
        }

        val seenSyllables = mutableSetOf<String>()
        val syllableById = mutableMapOf<String, SyllableItem>()
        syllables.forEach { s ->
            if (!seenSyllables.add(s.id)) issues.add("Duplicate syllable ID: ${s.id}")
            syllableById[s.id] = s
            val c = consonantById[s.consonantId]
            val v = vowelById[s.vowelId]
            if (c == null) issues.add("Syllable '${s.id}' references missing consonant '${s.consonantId}'")
            if (v == null) issues.add("Syllable '${s.id}' references missing vowel '${s.vowelId}'")
            if (c != null && v != null) {
                if (s.vowelId !in c.availableVowelIds) {
                    issues.add("Syllable '${s.id}' uses vowel '${s.vowelId}' not attested for '${s.consonantId}'")
                }
                val expected = c.glyph + v.glyph
                if (s.tifinagh != expected) {
                    issues.add("Syllable '${s.id}' orthographic mismatch: '${s.tifinagh}' != '$expected'")
                }
            }
            if (s.latinTransliteration.isBlank()) issues.add("Blank Latin reading for '${s.id}'")
            if (s.ipa.isBlank()) issues.add("Blank IPA for '${s.id}'")
            if (s.audioAssetId.isBlank()) issues.add("Blank audioAssetId for '${s.id}'")
            s.attestedWordIds.forEach { wid ->
                if (wid !in wordIds) issues.add("Syllable '${s.id}' references unknown word '$wid'")
            }
        }

        val seenSeq = mutableSetOf<String>()
        sequences.forEach { seq ->
            if (!seenSeq.add(seq.id)) issues.add("Duplicate sequence ID: ${seq.id}")
            if (seq.displayChunks.size < 2) issues.add("Sequence '${seq.id}' must have at least 2 chunks")
            seq.syllableIds.forEach { sid ->
                if (sid !in syllableById) issues.add("Sequence '${seq.id}' references missing syllable '$sid'")
            }
            if (seq.linkedWordId != null && seq.linkedWordId !in wordIds) {
                issues.add("Sequence '${seq.id}' links unknown word '${seq.linkedWordId}'")
            }
        }

        val seenBridge = mutableSetOf<String>()
        wordBridges.forEach { wb ->
            if (!seenBridge.add(wb.id)) issues.add("Duplicate word bridge ID: ${wb.id}")
            if (wb.exampleWordId !in wordIds) {
                issues.add("Word bridge '${wb.id}' references unknown word '${wb.exampleWordId}'")
            }
            val word = exampleWords.find { it.id == wb.exampleWordId }
            if (word != null && wb.chunks.joinToString("") != word.tifinagh) {
                issues.add("Word bridge '${wb.id}' chunks '${wb.chunks.joinToString("")}' do not equal '${word.tifinagh}'")
            }
            if (wb.chunks.size != wb.chunkReadings.size) {
                issues.add("Word bridge '${wb.id}' chunk/reading count mismatch")
            }
            wb.syllableIds.forEach { sid ->
                if (sid !in syllableById) issues.add("Word bridge '${wb.id}' references missing syllable '$sid'")
            }
        }

        return SyllableValidationReport(
            isValid = issues.isEmpty(),
            vowelCount = vowels.size,
            consonantCount = consonants.size,
            syllableCount = syllables.size,
            sequenceCount = sequences.size,
            wordBridgeCount = wordBridges.size,
            issues = issues
        )
    }
}
