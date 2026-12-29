package com.example.data.content

import com.example.domain.model.Chapter
import com.example.domain.model.ChapterSection
import com.example.domain.model.ChapterStatus

object ChapterCatalogData {

    val chapter1Sections: List<ChapterSection> = listOf(
        ChapterSection(
            id = "sec_1_meet",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 1,
            title = "Meet Tifinagh",
            purpose = "Understand the IRCAM writing system, left-to-right layout, and aids.",
            interactionLabel = "Guided intro",
            routeKey = "meet_tifinagh"
        ),
        ChapterSection(
            id = "sec_2_explore",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 2,
            title = "Explore the alphabet",
            purpose = "Browse all 33 letters by sound family or batch anytime.",
            interactionLabel = "Tap a letter",
            routeKey = "alphabet_grid"
        ),
        ChapterSection(
            id = "sec_3_batches",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 3,
            title = "Learn letters in batches",
            purpose = "Follow 7 calm, small sets using See → Hear → Understand → Say → Trace → Write → Recall → Use.",
            interactionLabel = "Letter lessons",
            routeKey = "lesson_batch"
        ),
        ChapterSection(
            id = "sec_4_hear",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 4,
            title = "Hear the sounds",
            purpose = "Build clear sound-to-letter associations with replayable cues.",
            interactionLabel = "Audio tasks",
            routeKey = "practice_hear"
        ),
        ChapterSection(
            id = "sec_5_write",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 5,
            title = "Write the letters",
            purpose = "Trace stroke guides, copy side-by-side, and write from memory.",
            interactionLabel = "Trace & draw",
            routeKey = "practice_write"
        ),
        ChapterSection(
            id = "sec_6_contrast",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 6,
            title = "Spot the difference",
            purpose = "Distinguish close shapes and plain vs emphatic sound pairs.",
            interactionLabel = "Contrast drills",
            routeKey = "practice_contrast"
        ),
        ChapterSection(
            id = "sec_7_games",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 7,
            title = "Play to remember",
            purpose = "Reinforce active recall with warm, varied mini-games.",
            interactionLabel = "Mini-games",
            routeKey = "practice_hub"
        ),
        ChapterSection(
            id = "sec_syllables",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 8,
            title = "Syllable Formation",
            purpose = "Combine consonants and vowels (e.g. ⴱ + ⴰ → ⴱⴰ), listen, read aloud, and build fluency before words.",
            interactionLabel = "Interactive lab",
            routeKey = "syllable_formation"
        ),
        ChapterSection(
            id = "sec_8_words",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 9,
            title = "Read your first examples",
            purpose = "Assemble everyday Souss Tachelhit words using letters you know.",
            interactionLabel = "Word builder",
            routeKey = "practice_words"
        ),
        ChapterSection(
            id = "sec_9_review",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 10,
            title = "Review due",
            purpose = "Revisit letters right before you forget them — zero streak pressure.",
            interactionLabel = "Adaptive review",
            routeKey = "practice_review"
        ),
        ChapterSection(
            id = "sec_10_challenge",
            chapterId = TifinaghAlphabetData.CHAPTER_ID,
            order = 11,
            title = "Chapter challenge",
            purpose = "Mixed assessment with a clear breakdown by learning skill.",
            interactionLabel = "Assessment",
            routeKey = "assessment"
        )
    )

    val chapters: List<Chapter> = listOf(
        Chapter(
            id = TifinaghAlphabetData.CHAPTER_ID,
            number = 1,
            title = "Alphabet — Neo-Tifinagh",
            description = "Build solid foundations across all 33 IRCAM Neo-Tifinagh letters with sound cues, handwriting, syllable formation, contrasts, and early reading.",
            status = ChapterStatus.AVAILABLE,
            contentVersion = 2,
            exampleCapabilities = "Recognition, listening, tracing, syllable formation, memory games, word building, assessment",
            sections = chapter1Sections
        ),
        Chapter(
            id = "ch2_vocabulary",
            number = 2,
            title = "Everyday Vocabulary",
            description = "Core words grouped by family, home, nature, food, and daily life.",
            status = ChapterStatus.PLANNED,
            contentVersion = 0,
            exampleCapabilities = "Themed word sets, visual memory, native audio packs"
        ),
        Chapter(
            id = "ch3_greetings",
            number = 3,
            title = "Greetings & Expressions",
            description = "Polite phrases, warm welcomes, and real-life social exchanges.",
            status = ChapterStatus.PLANNED,
            contentVersion = 0,
            exampleCapabilities = "Situational phrases, dialogue listening, reply choices"
        ),
        Chapter(
            id = "ch4_numbers",
            number = 4,
            title = "Numbers & Counting",
            description = "Numbers, prices, time, dates, and practical market tasks.",
            status = ChapterStatus.PLANNED,
            contentVersion = 0,
            exampleCapabilities = "Counting drills, quantities, listening comprehension"
        ),
        Chapter(
            id = "ch5_grammar",
            number = 5,
            title = "Grammar Essentials",
            description = "Nouns, construct state, verb aspects, and clear sentence patterns.",
            status = ChapterStatus.PLANNED,
            contentVersion = 0,
            exampleCapabilities = "Pattern builders, conjugation guides, contrast checks"
        ),
        Chapter(
            id = "ch6_reading",
            number = 6,
            title = "Guided Reading",
            description = "Short validated sentences, notes, and everyday stories.",
            status = ChapterStatus.PLANNED,
            contentVersion = 0,
            exampleCapabilities = "Graded reading passages, word lookup, comprehension"
        ),
        Chapter(
            id = "ch7_listening",
            number = 7,
            title = "Natural Listening",
            description = "Everyday Souss/Agadir speech recordings at natural pace.",
            status = ChapterStatus.PLANNED,
            contentVersion = 0,
            exampleCapabilities = "Multi-speaker clips, transcripts, key-detail checks"
        ),
        Chapter(
            id = "ch8_conversation",
            number = 8,
            title = "Conversation Practice",
            description = "Guided dialogues and speaking rehearsal for common moments.",
            status = ChapterStatus.PLANNED,
            contentVersion = 0,
            exampleCapabilities = "Role-play turns, self-recording comparisons"
        )
    )
}
