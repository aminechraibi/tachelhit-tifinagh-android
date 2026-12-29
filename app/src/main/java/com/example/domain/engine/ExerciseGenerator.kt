package com.example.domain.engine

import com.example.domain.model.ExampleWord
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ExerciseOption
import com.example.domain.model.ExercisePrompt
import com.example.domain.model.LearningItem
import kotlin.random.Random

/**
 * Reusable, deterministic-safe exercise engine.
 * Generates valid, unambiguous prompts strictly from the learner's active pool.
 */
object ExerciseGenerator {

    fun generateSession(
        kind: ExerciseKind,
        pool: List<LearningItem>,
        allLetters: List<LearningItem>,
        exampleWords: List<ExampleWord>,
        count: Int = 6,
        seed: Int = (System.currentTimeMillis() and 0x7FFFFFFF).toInt()
    ): List<ExercisePrompt> {
        val random = Random(seed)
        val effectivePool = if (pool.size >= 4) pool else allLetters.take(maxOf(5, pool.size))
        if (effectivePool.isEmpty()) return emptyList()

        return when (kind) {
            ExerciseKind.MATCH_PAIRS -> listOf(createMatchPairsPrompt(effectivePool, random))
            ExerciseKind.MEMORY_MATCH -> listOf(createMemoryMatchPrompt(effectivePool, random))
            ExerciseKind.BUILD_A_WORD -> createBuildWordPrompts(exampleWords, allLetters, effectivePool, count, random)
            ExerciseKind.WRITE_FROM_MEMORY -> effectivePool.shuffled(random).take(minOf(count, 4)).map { item ->
                ExercisePrompt(
                    id = "write_${item.id}_${random.nextInt()}",
                    kind = ExerciseKind.WRITE_FROM_MEMORY,
                    targetItem = item,
                    instruction = "Write the letter ${item.name} (${item.ipa}) from memory.",
                    promptAudioText = item.spokenCue,
                    explanation = "Compare your shape with the guide for ${item.glyph} (${item.name})."
                )
            }
            ExerciseKind.MIXED_CHALLENGE -> {
                val mixKinds = listOf(
                    ExerciseKind.FIND_THE_LETTER,
                    ExerciseKind.HEAR_AND_CHOOSE,
                    ExerciseKind.LETTER_TO_SOUND,
                    ExerciseKind.ODD_ONE_OUT,
                    ExerciseKind.LISTEN_DETECTIVE,
                    ExerciseKind.MISSING_LETTER
                )
                (0 until count).map { idx ->
                    val chosenKind = mixKinds[idx % mixKinds.size]
                    val target = effectivePool[random.nextInt(effectivePool.size)]
                    createSinglePrompt(chosenKind, target, effectivePool, allLetters, exampleWords, random, idx)
                }
            }
            else -> {
                val targets = effectivePool.shuffled(random)
                (0 until count).map { idx ->
                    val target = targets[idx % targets.size]
                    createSinglePrompt(kind, target, effectivePool, allLetters, exampleWords, random, idx)
                }
            }
        }
    }

    private fun createSinglePrompt(
        kind: ExerciseKind,
        target: LearningItem,
        pool: List<LearningItem>,
        allLetters: List<LearningItem>,
        exampleWords: List<ExampleWord>,
        random: Random,
        idx: Int
    ): ExercisePrompt {
        return when (kind) {
            ExerciseKind.FIND_THE_LETTER, ExerciseKind.QUICK_FLASH -> {
                val distractors = pickDistractors(target, pool, allLetters, 3, random)
                val options = (listOf(target) + distractors).shuffled(random).map {
                    ExerciseOption(
                        id = it.id,
                        label = it.glyph,
                        isTifinagh = true
                    )
                }
                ExercisePrompt(
                    id = "${kind.name}_${target.id}_$idx",
                    kind = kind,
                    targetItem = target,
                    instruction = "Find the letter for “${target.name}” (${target.ipa})",
                    promptAudioText = target.spokenCue,
                    options = options,
                    correctOptionId = target.id,
                    explanation = "${target.glyph} is ${target.name} — ${target.articulationCue}"
                )
            }

            ExerciseKind.HEAR_AND_CHOOSE -> {
                val distractors = pickDistractors(target, pool, allLetters, 3, random)
                val options = (listOf(target) + distractors).shuffled(random).map {
                    ExerciseOption(id = it.id, label = it.glyph, isTifinagh = true)
                }
                ExercisePrompt(
                    id = "hear_${target.id}_$idx",
                    kind = kind,
                    targetItem = target,
                    instruction = "Tap Listen, then choose the letter you hear.",
                    promptAudioText = target.spokenCue,
                    options = options,
                    correctOptionId = target.id,
                    explanation = "That cue belongs to ${target.glyph} (${target.name}, ${target.ipa})."
                )
            }

            ExerciseKind.LETTER_TO_SOUND -> {
                val distractors = pickDistractors(target, pool, allLetters, 3, random)
                val options = (listOf(target) + distractors).shuffled(random).map {
                    ExerciseOption(
                        id = it.id,
                        label = it.name,
                        secondaryLabel = it.ipa,
                        audioCue = it.spokenCue
                    )
                }
                ExercisePrompt(
                    id = "l2s_${target.id}_$idx",
                    kind = kind,
                    targetItem = target,
                    instruction = "Which sound belongs to this letter?",
                    promptGlyph = target.glyph,
                    promptAudioText = target.spokenCue,
                    options = options,
                    correctOptionId = target.id,
                    explanation = "${target.glyph} makes ${target.ipa} (${target.name}). ${target.tip}"
                )
            }

            ExerciseKind.ODD_ONE_OUT -> {
                val anchor = pickDistractors(target, pool, allLetters, 1, random).first()
                val items = listOf(anchor, anchor, anchor, target).shuffled(random)
                val oddIndex = items.indexOfFirst { it.id == target.id }
                val options = items.mapIndexed { i, item ->
                    ExerciseOption(
                        id = "slot_$i",
                        label = item.glyph,
                        isTifinagh = true
                    )
                }
                ExercisePrompt(
                    id = "odd_${target.id}_$idx",
                    kind = kind,
                    targetItem = target,
                    instruction = "Spot the odd letter out.",
                    options = options,
                    correctOptionId = "slot_$oddIndex",
                    explanation = "${target.glyph} (${target.name}) differs from ${anchor.glyph} (${anchor.name}). Look closely at the symmetry and strokes."
                )
            }

            ExerciseKind.LISTEN_DETECTIVE -> {
                val contrast = target.contrastIds
                    .mapNotNull { cid -> allLetters.find { it.id == cid } }
                    .firstOrNull()
                    ?: pickDistractors(target, pool, allLetters, 1, random).first()
                val options = listOf(target, contrast).shuffled(random).map {
                    ExerciseOption(
                        id = it.id,
                        label = it.glyph,
                        secondaryLabel = it.name,
                        isTifinagh = true
                    )
                }
                ExercisePrompt(
                    id = "det_${target.id}_$idx",
                    kind = kind,
                    targetItem = target,
                    instruction = "Listen closely — which of these two close letters matches the cue?",
                    promptAudioText = target.spokenCue,
                    options = options,
                    correctOptionId = target.id,
                    explanation = "Contrast: ${target.glyph} (${target.ipa}) vs ${contrast.glyph} (${contrast.ipa}). ${target.articulationCue}"
                )
            }

            ExerciseKind.MISSING_LETTER -> {
                val word = exampleWords.firstOrNull { w ->
                    w.letterIds.contains(target.id) && w.letterIds.size >= 3
                }
                if (word != null) {
                    val letterMap = allLetters.associateBy { it.id }
                    val missingPos = word.letterIds.indexOf(target.id)
                    val display = word.letterIds.mapIndexed { i, lid ->
                        if (i == missingPos) "◌" else (letterMap[lid]?.glyph ?: "")
                    }.joinToString(" ")
                    val distractors = pickDistractors(target, pool, allLetters, 3, random)
                    val options = (listOf(target) + distractors).shuffled(random).map {
                        ExerciseOption(id = it.id, label = it.glyph, isTifinagh = true)
                    }
                    ExercisePrompt(
                        id = "miss_${word.id}_$idx",
                        kind = kind,
                        targetItem = target,
                        instruction = "Complete the word “${word.meaning}” (${word.latinAid})",
                        promptGlyph = display,
                        promptAudioText = word.latinAid,
                        options = options,
                        correctOptionId = target.id,
                        explanation = "${word.tifinagh} means “${word.meaning}”. The missing letter is ${target.glyph} (${target.name}).",
                        exampleWord = word
                    )
                } else {
                    val seq = (listOf(target) + pickDistractors(target, pool, allLetters, 2, random)).shuffled(random)
                    val missingIdx = seq.indexOfFirst { it.id == target.id }
                    val display = seq.mapIndexed { i, l -> if (i == missingIdx) "◌" else l.glyph }.joinToString("  ")
                    val options = (listOf(target) + pickDistractors(target, pool, allLetters, 3, random)).shuffled(random).map {
                        ExerciseOption(id = it.id, label = it.glyph, isTifinagh = true)
                    }
                    ExercisePrompt(
                        id = "miss_seq_${target.id}_$idx",
                        kind = kind,
                        targetItem = target,
                        instruction = "Which letter is missing from the trio: ${seq.joinToString(", ") { it.name }}?",
                        promptGlyph = display,
                        options = options,
                        correctOptionId = target.id,
                        explanation = "The missing letter is ${target.glyph} (${target.name}, ${target.ipa})."
                    )
                }
            }

            else -> createSinglePrompt(ExerciseKind.FIND_THE_LETTER, target, pool, allLetters, exampleWords, random, idx)
        }
    }

    private fun createMatchPairsPrompt(pool: List<LearningItem>, random: Random): ExercisePrompt {
        val selected = pool.shuffled(random).take(minOf(4, pool.size))
        return ExercisePrompt(
            id = "match_${random.nextInt()}",
            kind = ExerciseKind.MATCH_PAIRS,
            targetItem = selected.first(),
            instruction = "Tap a Tifinagh letter and its matching name & sound.",
            pairItems = selected,
            explanation = "Great pairing! Matching glyph and sound strengthens retrieval."
        )
    }

    private fun createMemoryMatchPrompt(pool: List<LearningItem>, random: Random): ExercisePrompt {
        val selected = pool.shuffled(random).take(minOf(4, pool.size))
        return ExercisePrompt(
            id = "memory_${random.nextInt()}",
            kind = ExerciseKind.MEMORY_MATCH,
            targetItem = selected.first(),
            instruction = "Find all matching pairs of Tifinagh glyphs and sound cards.",
            pairItems = selected,
            explanation = "Nice memory rescue!"
        )
    }

    private fun createBuildWordPrompts(
        exampleWords: List<ExampleWord>,
        allLetters: List<LearningItem>,
        pool: List<LearningItem>,
        count: Int,
        random: Random
    ): List<ExercisePrompt> {
        val letterMap = allLetters.associateBy { it.id }
        val poolIds = pool.map { it.id }.toSet()
        val eligible = exampleWords.filter { w -> w.letterIds.count { it in poolIds } >= 2 }
            .ifEmpty { exampleWords }
            .shuffled(random)
            .take(minOf(count, exampleWords.size))

        return eligible.mapIndexed { idx, word ->
            val glyphs = word.letterIds.mapNotNull { letterMap[it]?.glyph }
            val extra = allLetters.filter { it.id !in word.letterIds }.shuffled(random).take(2).map { it.glyph }
            val targetItem = letterMap[word.letterIds.first()] ?: allLetters.first()
            ExercisePrompt(
                id = "build_${word.id}_$idx",
                kind = ExerciseKind.BUILD_A_WORD,
                targetItem = targetItem,
                instruction = "Build the Tachelhit word for “${word.meaning}” (${word.latinAid})",
                promptAudioText = word.latinAid,
                correctOptionId = word.tifinagh,
                explanation = "${word.tifinagh} (${word.latinAid}) — “${word.meaning}” (${word.variety}).",
                exampleWord = word,
                scrambledGlyphs = (glyphs + extra).shuffled(random)
            )
        }
    }

    private fun pickDistractors(
        target: LearningItem,
        pool: List<LearningItem>,
        allLetters: List<LearningItem>,
        needed: Int,
        random: Random
    ): List<LearningItem> {
        val candidates = (pool.filter { it.id != target.id } + allLetters.filter { it.id != target.id })
            .distinctBy { it.id }
            .filter { it.ipa != target.ipa }
        val preferredContrasts = target.contrastIds
            .mapNotNull { cid -> candidates.find { it.id == cid } }
        val rest = candidates.filter { c -> preferredContrasts.none { it.id == c.id } }.shuffled(random)
        return (preferredContrasts.take(1) + rest).distinctBy { it.id }.take(needed)
    }
}
