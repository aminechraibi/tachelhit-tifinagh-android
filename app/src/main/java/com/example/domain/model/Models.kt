package com.example.domain.model

enum class ChapterStatus {
    AVAILABLE,
    PLANNED
}

enum class LearningItemType {
    LETTER,
    WORD,
    PHRASE,
    GRAMMAR_CONCEPT
}

enum class LetterCategory(val displayName: String, val shortLabel: String) {
    VOWEL("Vowels", "Vowel"),
    CONSONANT("Core Consonants", "Consonant"),
    EMPHATIC("Emphatic Sounds", "Emphatic"),
    BACK_SOUND("Back & Throat Sounds", "Back"),
    LABIOVELAR("Labiovelars", "Labiovelar")
}

enum class SkillType(val displayName: String) {
    VISUAL_RECOGNITION("Recognition"),
    SOUND_ASSOCIATION("Listening"),
    DISCRIMINATION("Discrimination"),
    WRITING("Writing"),
    ACTIVE_RECALL("Recall"),
    WORD_READING("Word Reading")
}

enum class MasteryState(val label: String) {
    NEW("New"),
    LEARNING("Learning"),
    PRACTISING("Practising"),
    FAMILIAR("Familiar"),
    MASTERED("Mastered"),
    REVIEW_DUE("Review due")
}

enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    ARABIC("ar", "العربية", true),
    FRENCH("fr", "Français", false),
    ENGLISH("en", "English", false)
}

enum class ExerciseKind(
    val title: String,
    val funName: String,
    val subtitle: String,
    val primarySkill: SkillType,
    val isTimed: Boolean = false
) {
    FIND_THE_LETTER(
        title = "Find the letter",
        funName = "Shape hunter",
        subtitle = "Spot the target Tifinagh glyph among distractors",
        primarySkill = SkillType.VISUAL_RECOGNITION
    ),
    HEAR_AND_CHOOSE(
        title = "Hear and choose",
        funName = "Sound detective",
        subtitle = "Listen to the sound cue and select its letter",
        primarySkill = SkillType.SOUND_ASSOCIATION
    ),
    LETTER_TO_SOUND(
        title = "Letter to sound",
        funName = "Voice match",
        subtitle = "Match a displayed letter to its sound clue",
        primarySkill = SkillType.SOUND_ASSOCIATION
    ),
    MATCH_PAIRS(
        title = "Match pairs",
        funName = "Pair linker",
        subtitle = "Connect Tifinagh letters with their names and sounds",
        primarySkill = SkillType.VISUAL_RECOGNITION
    ),
    ODD_ONE_OUT(
        title = "Odd one out",
        funName = "Sharp eye",
        subtitle = "Find the letter that doesn't match the others",
        primarySkill = SkillType.DISCRIMINATION
    ),
    MISSING_LETTER(
        title = "Missing letter",
        funName = "Gap filler",
        subtitle = "Complete a short sequence or word",
        primarySkill = SkillType.ACTIVE_RECALL
    ),
    MEMORY_MATCH(
        title = "Memory match",
        funName = "Memory rescue",
        subtitle = "Flip and pair glyphs with their sound cues",
        primarySkill = SkillType.ACTIVE_RECALL
    ),
    LISTEN_DETECTIVE(
        title = "Listen detective",
        funName = "Sound contrast",
        subtitle = "Tell apart visually or acoustically close pairs",
        primarySkill = SkillType.DISCRIMINATION
    ),
    BUILD_A_WORD(
        title = "Build a word",
        funName = "Word builder",
        subtitle = "Arrange learned letters into a Tachelhit word",
        primarySkill = SkillType.WORD_READING
    ),
    QUICK_FLASH(
        title = "Quick flash",
        funName = "Speed recall",
        subtitle = "Optional gentle timer for familiar letters",
        primarySkill = SkillType.VISUAL_RECOGNITION,
        isTimed = true
    ),
    WRITE_FROM_MEMORY(
        title = "Write from memory",
        funName = "Blank slate",
        subtitle = "Draw a learned letter and compare to the guide",
        primarySkill = SkillType.WRITING
    ),
    MIXED_CHALLENGE(
        title = "Mixed challenge",
        funName = "Daily mystery",
        subtitle = "A short varied mix of recognition, sound & recall",
        primarySkill = SkillType.ACTIVE_RECALL
    )
}

enum class ConfidenceLevel(val label: String) {
    UNSURE("Still unsure"),
    OK("Getting there"),
    CONFIDENT("Got it clearly")
}

data class StrokePoint(val x: Float, val y: Float)

data class StrokePath(
    val points: List<StrokePoint>,
    val isDot: Boolean = false
)

data class ExampleWord(
    val id: String,
    val tifinagh: String,
    val latinAid: String,
    val arabicAid: String,
    val meaning: String,
    val letterIds: List<String>,
    val variety: String = "Souss / Agadir",
    val reviewStatus: String = "reference_draft"
)

data class ReviewMetadata(
    val variety: String = "Souss / Agadir",
    val source: String = "IRCAM Neo-Tifinagh standard",
    val audioStatus: String = "Reference guide cue (native audio pack slot ready)",
    val validationStatus: String = "reference_draft",
    val contentVersion: Int = 1
)

data class LearningItem(
    val id: String,
    val type: LearningItemType = LearningItemType.LETTER,
    val chapterId: String,
    val batchId: Int,
    val order: Int,
    val glyph: String,
    val unicodeHex: String,
    val name: String,
    val ipa: String,
    val latinAid: String,
    val arabicAid: String,
    val spokenCue: String,
    val category: LetterCategory,
    val articulationTitle: String,
    val articulationCue: String,
    val tip: String,
    val contrastIds: List<String>,
    val strokes: List<StrokePath>,
    val examples: List<ExampleWord>,
    val reviewMetadata: ReviewMetadata = ReviewMetadata()
)

data class BatchInfo(
    val id: Int,
    val title: String,
    val subtitle: String,
    val letterIds: List<String>
)

data class ChapterSection(
    val id: String,
    val chapterId: String,
    val order: Int,
    val title: String,
    val purpose: String,
    val interactionLabel: String,
    val routeKey: String
)

data class Chapter(
    val id: String,
    val number: Int,
    val title: String,
    val description: String,
    val status: ChapterStatus,
    val contentVersion: Int,
    val exampleCapabilities: String,
    val sections: List<ChapterSection> = emptyList()
)

data class ItemProgress(
    val learningItemId: String,
    val seen: Boolean = false,
    val audioPlayedCount: Int = 0,
    val soundCorrectCount: Int = 0,
    val soundAttemptCount: Int = 0,
    val visualCorrectCount: Int = 0,
    val visualAttemptCount: Int = 0,
    val writingCompletedCount: Int = 0,
    val recallCorrectCount: Int = 0,
    val recallAttemptCount: Int = 0,
    val discriminationCorrectCount: Int = 0,
    val discriminationAttemptCount: Int = 0,
    val wordReadingCorrectCount: Int = 0,
    val wordReadingAttemptCount: Int = 0,
    val lastReviewedAt: Long = 0L,
    val nextReviewAt: Long = 0L,
    val reviewIntervalMillis: Long = 0L,
    val lastConfidence: ConfidenceLevel? = null,
    val contentVersionSeen: Int = 1
) {
    val totalAttempts: Int
        get() = soundAttemptCount + visualAttemptCount + recallAttemptCount +
            discriminationAttemptCount + wordReadingAttemptCount

    val totalCorrect: Int
        get() = soundCorrectCount + visualCorrectCount + recallCorrectCount +
            discriminationCorrectCount + wordReadingCorrectCount

    val recentAccuracy: Float
        get() = if (totalAttempts == 0) 0f else totalCorrect.toFloat() / totalAttempts.toFloat()
}

data class AttemptRecord(
    val id: Long = 0L,
    val learningItemId: String,
    val skill: SkillType,
    val exerciseKind: ExerciseKind,
    val isCorrect: Boolean,
    val responseTimeMillis: Long,
    val confidence: ConfidenceLevel? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class SkillSummary(
    val skill: SkillType,
    val attempts: Int,
    val correct: Int
) {
    val accuracy: Float
        get() = if (attempts == 0) 0f else correct.toFloat() / attempts.toFloat()
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val appLanguage: AppLanguage = AppLanguage.ARABIC,
    val showLatinAid: Boolean = true,
    val showArabicAid: Boolean = true,
    val showIpa: Boolean = true,
    val defaultSlowAudio: Boolean = false,
    val reducedMotion: Boolean = false,
    val largeGlyphs: Boolean = false,
    val offlinePackDownloaded: Boolean = true,
    val introCompleted: Boolean = false,
    val preferredInterfaceNote: String = "العربية / Français • Souss/Agadir Tachelhit"
)

data class ExercisePrompt(
    val id: String,
    val kind: ExerciseKind,
    val targetItem: LearningItem,
    val instruction: String,
    val promptGlyph: String? = null,
    val promptAudioText: String? = null,
    val options: List<ExerciseOption> = emptyList(),
    val correctOptionId: String = "",
    val explanation: String = "",
    val pairItems: List<LearningItem> = emptyList(),
    val exampleWord: ExampleWord? = null,
    val scrambledGlyphs: List<String> = emptyList()
)

data class ExerciseOption(
    val id: String,
    val label: String,
    val secondaryLabel: String? = null,
    val isTifinagh: Boolean = false,
    val audioCue: String? = null
)

data class AssessmentResult(
    val timestamp: Long,
    val totalQuestions: Int,
    val correctQuestions: Int,
    val skillBreakdown: List<SkillSummary>,
    val weakLetterIds: List<String>
)
