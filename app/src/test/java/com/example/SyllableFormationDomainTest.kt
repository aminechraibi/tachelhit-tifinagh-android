package com.example

import com.example.data.content.ChapterCatalogData
import com.example.data.content.SyllableFormationData
import com.example.data.content.SyllableRepositoryImpl
import com.example.data.content.TifinaghAlphabetData
import com.example.domain.engine.SyllableExerciseGenerator
import com.example.domain.model.AppLanguage
import com.example.domain.model.SyllableActivityKind
import com.example.domain.model.SyllableAudioStatus
import com.example.domain.model.SyllableDifficultyLevel
import com.example.ui.i18n.syllableCopyFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyllableFormationDomainTest {

    private val repo = SyllableRepositoryImpl()
    private val chapterId = TifinaghAlphabetData.CHAPTER_ID

    @Test
    fun syllableInventoryPassesLinguisticAndStructuralValidation() {
        val report = repo.getValidationReport(chapterId)
        assertTrue("Expected valid syllable report, issues: ${report.issues}", report.isValid)
        assertEquals(4, report.vowelCount)
        assertTrue(report.consonantCount >= 15)
        assertTrue(report.syllableCount >= 40)
        assertTrue(report.sequenceCount >= 5)
        assertTrue(report.wordBridgeCount >= 6)
    }

    @Test
    fun yabCombinesWithThreeFullVowelsAccurately() {
        val ba = repo.combine(chapterId, "tif_yab", "tif_ya")
        val bi = repo.combine(chapterId, "tif_yab", "tif_yi")
        val bu = repo.combine(chapterId, "tif_yab", "tif_yu")

        assertNotNull(ba)
        assertNotNull(bi)
        assertNotNull(bu)

        assertEquals("ⴱⴰ", ba!!.tifinagh)
        assertEquals("ba", ba.latinTransliteration)
        assertEquals("/ba/", ba.ipa)
        assertTrue(ba.attestedWordIds.contains("ex_baba"))

        assertEquals("ⴱⵉ", bi!!.tifinagh)
        assertEquals("bi", bi.latinTransliteration)
        assertEquals("/bi/", bi.ipa)

        assertEquals("ⴱⵓ", bu!!.tifinagh)
        assertEquals("bu", bu.latinTransliteration)
        assertEquals("/bu/", bu.ipa)
    }

    @Test
    fun respectsLinguisticConstraintsForSchwaLabiovelarsAndEmphatics() {
        val schwa = repo.getVowels(chapterId).first { it.letterId == "tif_yey" }
        assertFalse("Schwa should not be treated as a free combining vowel", schwa.isFullCombiningVowel)
        assertNull(repo.combine(chapterId, "tif_yab", "tif_yey"))

        // Labiovelars do not auto-generate redundant *kwu / *gwu
        assertNotNull(repo.combine(chapterId, "tif_yakw", "tif_ya"))
        assertNotNull(repo.combine(chapterId, "tif_yakw", "tif_yi"))
        assertNull(repo.combine(chapterId, "tif_yakw", "tif_yu"))
        assertNull(repo.combine(chapterId, "tif_yagw", "tif_yu"))

        // Emphatics separate orthographic spelling from pharyngeal phonetic coloring
        val emphaticTa = repo.combine(chapterId, "tif_yatt", "tif_ya")!!
        assertEquals("ⵟⴰ", emphaticTa.tifinagh)
        assertTrue("Expected pharyngealized IPA note", emphaticTa.ipa.contains("ˤ"))
        assertNotNull(emphaticTa.phoneticNoteKey)

        // All bundled cues honestly remain REFERENCE_CUE pending native-speaker recordings
        assertTrue(repo.getSyllables(chapterId).all { it.audioStatus == SyllableAudioStatus.REFERENCE_CUE })
    }

    @Test
    fun allLevel6WordBridgesMatchVerifiedExampleWords() {
        val wordsById = TifinaghAlphabetData.exampleWords.associateBy { it.id }
        val bridges = repo.getWordBridges(chapterId)
        assertTrue(bridges.isNotEmpty())
        bridges.forEach { bridge ->
            val word = wordsById[bridge.exampleWordId]
            assertNotNull("Missing example word ${bridge.exampleWordId}", word)
            assertEquals(word!!.tifinagh, bridge.chunks.joinToString(""))
            assertEquals(bridge.chunks.size, bridge.chunkReadings.size)
        }
    }

    @Test
    fun allSixActivitiesGenerateDeterministicValidPrompts() {
        val syllables = repo.getSyllables(chapterId)
        val consonants = repo.getConsonants(chapterId)
        val vowels = repo.getVowels(chapterId)

        SyllableActivityKind.entries.forEach { kind ->
            val firstRun = SyllableExerciseGenerator.generateSession(
                kind = kind,
                level = kind.defaultLevel,
                syllables = syllables,
                consonants = consonants,
                vowels = vowels,
                count = 4,
                seed = 1234
            )
            val secondRun = SyllableExerciseGenerator.generateSession(
                kind = kind,
                level = kind.defaultLevel,
                syllables = syllables,
                consonants = consonants,
                vowels = vowels,
                count = 4,
                seed = 1234
            )
            assertTrue("Activity $kind must produce prompts", firstRun.isNotEmpty())
            assertEquals("Activity $kind must be deterministic", firstRun.map { it.id }, secondRun.map { it.id })

            when (kind) {
                SyllableActivityKind.LISTEN_IDENTIFY,
                SyllableActivityKind.QUICK_CHALLENGE -> {
                    firstRun.forEach { p ->
                        assertEquals(4, p.options.size)
                        assertTrue(p.options.any { it.id == p.correctOptionId })
                    }
                }
                SyllableActivityKind.BUILD_SYLLABLE -> {
                    firstRun.forEach { p ->
                        assertTrue(p.consonantChoices.any { it.letterId == p.targetSyllable.consonantId })
                        assertTrue(p.vowelChoices.any { it.letterId == p.targetSyllable.vowelId })
                    }
                }
                SyllableActivityKind.MEMORY_CHALLENGE -> {
                    assertTrue(firstRun.first().pairSyllables.size >= 4)
                }
                SyllableActivityKind.DISCOVER,
                SyllableActivityKind.READ_ALOUD -> {
                    assertEquals(4, firstRun.size)
                }
            }
        }

        // Quick challenge respects reduced motion with gentler reveal duration
        val standardFlash = SyllableExerciseGenerator.generateSession(
            kind = SyllableActivityKind.QUICK_CHALLENGE,
            level = SyllableDifficultyLevel.LEVEL_4_LISTEN,
            syllables = syllables,
            consonants = consonants,
            vowels = vowels,
            count = 1,
            seed = 7,
            reducedMotion = false
        ).first().flashDurationMillis
        val reducedFlash = SyllableExerciseGenerator.generateSession(
            kind = SyllableActivityKind.QUICK_CHALLENGE,
            level = SyllableDifficultyLevel.LEVEL_4_LISTEN,
            syllables = syllables,
            consonants = consonants,
            vowels = vowels,
            count = 1,
            seed = 7,
            reducedMotion = true
        ).first().flashDurationMillis
        assertTrue(reducedFlash > standardFlash)
    }

    @Test
    fun chapter1PlacesSyllablesAfterAlphabetLessonsAndBeforeWords() {
        val sections = ChapterCatalogData.chapter1Sections.sortedBy { it.order }
        val hearOrder = sections.first { it.id == "sec_4_hear" }.order
        val sylOrder = sections.first { it.id == "sec_syllables" }.order
        val wordsOrder = sections.first { it.id == "sec_8_words" }.order

        assertTrue("Syllables must come after pronunciation lessons", sylOrder > hearOrder)
        assertTrue("Syllables must come before simple words", sylOrder < wordsOrder)
        assertEquals("Formation des syllabes", syllableCopyFor(AppLanguage.FRENCH).screenTitle)
        assertEquals("Syllable Formation", syllableCopyFor(AppLanguage.ENGLISH).screenTitle)
        assertEquals("تكوين المقاطع", syllableCopyFor(AppLanguage.ARABIC).screenTitle)
        assertTrue(SyllableFormationData.sequences.any { it.linkedWordId == "ex_baba" })
    }
}
