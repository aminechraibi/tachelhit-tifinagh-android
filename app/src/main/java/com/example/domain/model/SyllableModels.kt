package com.example.domain.model

/**
 * Reusable, chapter-agnostic domain models for Tifinagh syllable formation.
 * Keeps linguistic inventory, orthographic forms, phonetic notes, and audio
 * verification metadata strictly separate from UI components.
 */
enum class SyllableValidationStatus {
    /** Teaching syllable pending formal native-speaker panel review. */
    REFERENCE_DRAFT,
    /** Directly attested inside a referenced Souss/Agadir Tachelhit word. */
    ATTESTED_IN_WORD
}

enum class SyllableAudioStatus {
    /** Gentle on-device reference cue; slot reserved for native-speaker pack. */
    REFERENCE_CUE,
    /** Verified native-speaker recording bundled or downloaded offline. */
    NATIVE_VERIFIED
}

enum class SyllableDifficultyLevel(val number: Int) {
    LEVEL_1_LETTERS(1),
    LEVEL_2_COMBINE_ONE(2),
    LEVEL_3_RECOGNIZE(3),
    LEVEL_4_LISTEN(4),
    LEVEL_5_SEQUENCES(5),
    LEVEL_6_WORDS(6)
}

enum class SyllableActivityKind(
    val code: String,
    val letterBadge: String,
    val primarySkill: SkillType,
    val defaultLevel: SyllableDifficultyLevel
) {
    DISCOVER("discover", "A", SkillType.VISUAL_RECOGNITION, SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE),
    LISTEN_IDENTIFY("listen", "B", SkillType.SOUND_ASSOCIATION, SyllableDifficultyLevel.LEVEL_4_LISTEN),
    READ_ALOUD("read_aloud", "C", SkillType.SOUND_ASSOCIATION, SyllableDifficultyLevel.LEVEL_3_RECOGNIZE),
    BUILD_SYLLABLE("build", "D", SkillType.ACTIVE_RECALL, SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE),
    MEMORY_CHALLENGE("memory", "E", SkillType.ACTIVE_RECALL, SyllableDifficultyLevel.LEVEL_3_RECOGNIZE),
    QUICK_CHALLENGE("quick", "F", SkillType.VISUAL_RECOGNITION, SyllableDifficultyLevel.LEVEL_5_SEQUENCES)
}

data class SyllableVowelSpec(
    val letterId: String,
    val glyph: String,
    val name: String,
    val latinAid: String,
    val arabicAid: String,
    val ipa: String,
    /** Only the 3 full IRCAM vowels (ⴰ ⵉ ⵓ) combine freely; schwa ⴻ is orthographic/epenthetic. */
    val isFullCombiningVowel: Boolean,
    val noteKey: String
)

data class SyllableConsonantSpec(
    val letterId: String,
    val glyph: String,
    val name: String,
    val latinAid: String,
    val arabicAid: String,
    val ipa: String,
    val groupOrder: Int,
    val isEmphatic: Boolean = false,
    val isLabialized: Boolean = false,
    val availableVowelIds: List<String>,
    val phoneticNoteKey: String? = null
)

data class SyllableItem(
    val id: String,
    val chapterId: String,
    val consonantId: String,
    val vowelId: String,
    val consonantGlyph: String,
    val vowelGlyph: String,
    /** Orthographic IRCAM Neo-Tifinagh sequence (consonant + vowel). */
    val tifinagh: String,
    /** Approximate Latin reading guide. */
    val latinTransliteration: String,
    /** Approximate Arabic reading guide. */
    val arabicAid: String,
    /** Broad/narrow phonetic realization distinguishing orthography from pronunciation. */
    val ipa: String,
    val spokenCue: String,
    val audioAssetId: String,
    val audioStatus: SyllableAudioStatus = SyllableAudioStatus.REFERENCE_CUE,
    val validationStatus: SyllableValidationStatus = SyllableValidationStatus.REFERENCE_DRAFT,
    val difficultyLevel: SyllableDifficultyLevel = SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE,
    val attestedWordIds: List<String> = emptyList(),
    val phoneticNoteKey: String? = null,
    val isNaturalInTachelhit: Boolean = true,
    val variety: String = "Souss / Agadir",
    val source: String = "IRCAM Neo-Tifinagh standard"
)

/**
 * Simple multi-syllable reading sequence for Level 5.
 * Uses only verified syllables or segments of attested words — never invented words.
 */
data class SyllableSequence(
    val id: String,
    val chapterId: String,
    val syllableIds: List<String>,
    val displayChunks: List<String>,
    val latinReading: String,
    val ipa: String,
    val linkedWordId: String? = null,
    val noteKey: String? = null
)

/**
 * Connects learned syllables directly to an already-verified ExampleWord for Level 6.
 */
data class SyllableWordBridge(
    val id: String,
    val chapterId: String,
    val exampleWordId: String,
    val chunks: List<String>,
    val chunkReadings: List<String>,
    val syllableIds: List<String>
)

data class SyllableOption(
    val id: String,
    val label: String,
    val secondaryLabel: String? = null,
    val isTifinagh: Boolean = false
)

data class SyllablePrompt(
    val id: String,
    val kind: SyllableActivityKind,
    val level: SyllableDifficultyLevel,
    val targetSyllable: SyllableItem,
    val options: List<SyllableOption> = emptyList(),
    val correctOptionId: String = "",
    val consonantChoices: List<SyllableConsonantSpec> = emptyList(),
    val vowelChoices: List<SyllableVowelSpec> = emptyList(),
    val pairSyllables: List<SyllableItem> = emptyList(),
    val showAidInPrompt: Boolean = false,
    val flashDurationMillis: Long = 1800L
)

data class SyllableValidationReport(
    val isValid: Boolean,
    val vowelCount: Int,
    val consonantCount: Int,
    val syllableCount: Int,
    val sequenceCount: Int,
    val wordBridgeCount: Int,
    val issues: List<String>
)

data class SyllableProgressSummary(
    val totalSyllables: Int = 0,
    val seenCount: Int = 0,
    val practisedCount: Int = 0,
    val masteredCount: Int = 0,
    val progressFraction: Float = 0f,
    val unlockedLevel: Int = 1
)
