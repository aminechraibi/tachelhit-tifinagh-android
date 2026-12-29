package com.example.domain.engine

import com.example.domain.model.SyllableActivityKind
import com.example.domain.model.SyllableConsonantSpec
import com.example.domain.model.SyllableDifficultyLevel
import com.example.domain.model.SyllableItem
import com.example.domain.model.SyllableOption
import com.example.domain.model.SyllablePrompt
import com.example.domain.model.SyllableVowelSpec
import kotlin.random.Random

/**
 * Pure deterministic exercise generator for all 6 syllable formation activities (A–F).
 * Works with any chapter's syllable inventory.
 */
object SyllableExerciseGenerator {

    fun generateSession(
        kind: SyllableActivityKind,
        level: SyllableDifficultyLevel,
        syllables: List<SyllableItem>,
        consonants: List<SyllableConsonantSpec>,
        vowels: List<SyllableVowelSpec>,
        count: Int = 6,
        seed: Int = System.currentTimeMillis().toInt(),
        reducedMotion: Boolean = false
    ): List<SyllablePrompt> {
        val natural = syllables.filter { it.isNaturalInTachelhit }
        if (natural.isEmpty()) return emptyList()

        val rng = Random(seed)
        val fullVowels = vowels.filter { it.isFullCombiningVowel }
        val pool = selectPoolForLevel(level, natural)
        val safePool = if (pool.isNotEmpty()) pool else natural
        val consonantById = consonants.associateBy { it.letterId }

        return when (kind) {
            SyllableActivityKind.DISCOVER -> {
                val ordered = safePool.take(count.coerceAtLeast(1))
                ordered.mapIndexed { idx, syl ->
                    SyllablePrompt(
                        id = "syl_disc_${idx}_${syl.id}",
                        kind = kind,
                        level = level,
                        targetSyllable = syl,
                        showAidInPrompt = true
                    )
                }
            }

            SyllableActivityKind.MEMORY_CHALLENGE -> {
                val pairCount = when {
                    level.number >= 4 && natural.size >= 6 -> 6
                    natural.size >= 4 -> 4
                    else -> natural.size
                }
                val selected = safePool.shuffled(rng).take(pairCount)
                listOf(
                    SyllablePrompt(
                        id = "syl_mem_${seed}",
                        kind = kind,
                        level = level,
                        targetSyllable = selected.first(),
                        pairSyllables = selected
                    )
                )
            }

            SyllableActivityKind.BUILD_SYLLABLE -> {
                val targets = safePool.shuffled(rng).take(count.coerceAtMost(safePool.size))
                targets.mapIndexed { idx, target ->
                    val targetConsonant = consonantById[target.consonantId]
                    val otherConsonants = consonants
                        .filter { it.letterId != target.consonantId && target.vowelId in it.availableVowelIds }
                        .shuffled(rng)
                        .take(3)
                    val cChoices = (listOfNotNull(targetConsonant) + otherConsonants)
                        .distinctBy { it.letterId }
                        .shuffled(rng)
                    SyllablePrompt(
                        id = "syl_build_${idx}_${target.id}",
                        kind = kind,
                        level = level,
                        targetSyllable = target,
                        consonantChoices = cChoices,
                        vowelChoices = fullVowels
                    )
                }
            }

            SyllableActivityKind.READ_ALOUD -> {
                val targets = safePool.shuffled(rng).take(count.coerceAtMost(safePool.size))
                targets.mapIndexed { idx, target ->
                    SyllablePrompt(
                        id = "syl_read_${idx}_${target.id}",
                        kind = kind,
                        level = level,
                        targetSyllable = target,
                        showAidInPrompt = level.number <= 2
                    )
                }
            }

            SyllableActivityKind.LISTEN_IDENTIFY,
            SyllableActivityKind.QUICK_CHALLENGE -> {
                val targets = safePool.shuffled(rng).take(count.coerceAtMost(safePool.size))
                val flashMs = when {
                    reducedMotion -> 3000L
                    level.number <= 2 -> 2400L
                    level.number <= 4 -> 1800L
                    else -> 1300L
                }
                targets.mapIndexed { idx, target ->
                    val distractors = pickSmartDistractors(target, natural, rng, 3)
                    val opts = (listOf(target) + distractors)
                        .distinctBy { it.id }
                        .shuffled(rng)
                        .map { s ->
                            SyllableOption(
                                id = s.id,
                                label = s.tifinagh,
                                secondaryLabel = if (level.number <= 2 && kind == SyllableActivityKind.QUICK_CHALLENGE) s.latinTransliteration else null,
                                isTifinagh = true
                            )
                        }
                    SyllablePrompt(
                        id = "syl_${kind.code}_${idx}_${target.id}",
                        kind = kind,
                        level = level,
                        targetSyllable = target,
                        options = opts,
                        correctOptionId = target.id,
                        showAidInPrompt = false,
                        flashDurationMillis = flashMs
                    )
                }
            }
        }
    }

    private fun selectPoolForLevel(
        level: SyllableDifficultyLevel,
        syllables: List<SyllableItem>
    ): List<SyllableItem> = when (level) {
        SyllableDifficultyLevel.LEVEL_1_LETTERS ->
            syllables.filter { it.consonantId in setOf("tif_yab", "tif_yam", "tif_yan") }
        SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE ->
            syllables.filter { it.consonantId in setOf("tif_yab", "tif_yam", "tif_yan", "tif_yat", "tif_yad") }
        SyllableDifficultyLevel.LEVEL_3_RECOGNIZE ->
            syllables.filter { it.consonantId in setOf("tif_yab", "tif_yam", "tif_yan", "tif_yat", "tif_yad", "tif_yal", "tif_yar", "tif_yas", "tif_yaz") }
        SyllableDifficultyLevel.LEVEL_4_LISTEN ->
            syllables.filter { it.difficultyLevel.number <= 4 }
        SyllableDifficultyLevel.LEVEL_5_SEQUENCES,
        SyllableDifficultyLevel.LEVEL_6_WORDS ->
            syllables
    }

    private fun pickSmartDistractors(
        target: SyllableItem,
        all: List<SyllableItem>,
        rng: Random,
        needed: Int
    ): List<SyllableItem> {
        // Prefer same consonant (different vowel) + same vowel (different consonant)
        val sameConsonant = all.filter { it.id != target.id && it.consonantId == target.consonantId }.shuffled(rng)
        val sameVowel = all.filter { it.id != target.id && it.vowelId == target.vowelId && it.consonantId != target.consonantId }.shuffled(rng)
        val fallback = all.filter { it.id != target.id }.shuffled(rng)

        val picked = mutableListOf<SyllableItem>()
        picked.addAll(sameConsonant.take(2))
        picked.addAll(sameVowel.take(2))
        for (item in fallback) {
            if (picked.size >= needed) break
            if (picked.none { it.id == item.id }) picked.add(item)
        }
        return picked.take(needed)
    }
}
