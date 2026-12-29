package com.example.data.content

import com.example.domain.model.SyllableAudioStatus
import com.example.domain.model.SyllableConsonantSpec
import com.example.domain.model.SyllableDifficultyLevel
import com.example.domain.model.SyllableItem
import com.example.domain.model.SyllableSequence
import com.example.domain.model.SyllableValidationStatus
import com.example.domain.model.SyllableVowelSpec
import com.example.domain.model.SyllableWordBridge

/**
 * Curated Chapter 1 syllable formation dataset grounded in IRCAM Neo-Tifinagh
 * orthographic conventions for Souss / Agadir Tachelhit.
 *
 * Linguistic safeguards:
 * - Only the 3 full phonemic vowels (ⴰ /a/, ⵉ /i/, ⵓ /u/) combine freely.
 * - Neutral schwa ⴻ /ə/ is marked non-combining (epenthetic/orthographic).
 * - Emphatic consonants (ⵟ, ⴹ) carry explicit pharyngeal vowel coloring notes.
 * - Labiovelar ⴽⵯ /kʷ/ and ⴳⵯ /ɡʷ/ do not generate redundant rounded *kʷu / *gʷu.
 * - All audio items are honestly tagged REFERENCE_CUE pending native-speaker packs.
 * - Every Level 6 word bridge maps directly to an existing verified ExampleWord.
 */
object SyllableFormationData {

    const val CHAPTER_ID = TifinaghAlphabetData.CHAPTER_ID

    private val fullVowelIds = listOf("tif_ya", "tif_yi", "tif_yu")
    private val labiovelarVowelIds = listOf("tif_ya", "tif_yi")

    val vowels: List<SyllableVowelSpec> = listOf(
        SyllableVowelSpec(
            letterId = "tif_ya",
            glyph = "ⴰ",
            name = "ya",
            latinAid = "a",
            arabicAid = "ا / فتحة",
            ipa = "/a/",
            isFullCombiningVowel = true,
            noteKey = "vowel_a"
        ),
        SyllableVowelSpec(
            letterId = "tif_yi",
            glyph = "ⵉ",
            name = "yi",
            latinAid = "i",
            arabicAid = "ي / كسرة",
            ipa = "/i/",
            isFullCombiningVowel = true,
            noteKey = "vowel_i"
        ),
        SyllableVowelSpec(
            letterId = "tif_yu",
            glyph = "ⵓ",
            name = "yu",
            latinAid = "u",
            arabicAid = "و / ضمة",
            ipa = "/u/",
            isFullCombiningVowel = true,
            noteKey = "vowel_u"
        ),
        SyllableVowelSpec(
            letterId = "tif_yey",
            glyph = "ⴻ",
            name = "yey",
            latinAid = "e",
            arabicAid = "سكون / شوا",
            ipa = "/ə/",
            isFullCombiningVowel = false,
            noteKey = "vowel_schwa"
        )
    )

    val consonants: List<SyllableConsonantSpec> = listOf(
        // Starter set (includes spec's illustrative ⴱ first!)
        SyllableConsonantSpec("tif_yab", "ⴱ", "yab", "b", "ب", "/b/", 1, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yam", "ⵎ", "yam", "m", "م", "/m/", 1, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yan", "ⵏ", "yan", "n", "ن", "/n/", 1, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yat", "ⵜ", "yat", "t", "ت", "/t/", 2, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yad", "ⴷ", "yad", "d", "د", "/d/", 2, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yal", "ⵍ", "yal", "l", "ل", "/l/", 2, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yar", "ⵔ", "yar", "r", "ر", "/r/", 2, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yas", "ⵙ", "yas", "s", "س", "/s/", 3, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yaz", "ⵣ", "yaz", "z", "ز", "/z/", 3, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yaf", "ⴼ", "yaf", "f", "ف", "/f/", 3, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yaw", "ⵡ", "yaw", "w", "و", "/w/", 3, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yag", "ⴳ", "yag", "g", "ڭ", "/ɡ/", 4, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec("tif_yak", "ⴽ", "yak", "k", "ك", "/k/", 4, availableVowelIds = fullVowelIds),
        SyllableConsonantSpec(
            letterId = "tif_yatt",
            glyph = "ⵟ",
            name = "yatt",
            latinAid = "ṭ",
            arabicAid = "ط",
            ipa = "/tˤ/",
            groupOrder = 5,
            isEmphatic = true,
            availableVowelIds = fullVowelIds,
            phoneticNoteKey = "emphatic_coloring"
        ),
        SyllableConsonantSpec(
            letterId = "tif_yadd",
            glyph = "ⴹ",
            name = "yadd",
            latinAid = "ḍ",
            arabicAid = "ض",
            ipa = "/dˤ/",
            groupOrder = 5,
            isEmphatic = true,
            availableVowelIds = fullVowelIds,
            phoneticNoteKey = "emphatic_coloring"
        ),
        SyllableConsonantSpec(
            letterId = "tif_yakw",
            glyph = "ⴽⵯ",
            name = "yakw",
            latinAid = "kʷ",
            arabicAid = "كْو",
            ipa = "/kʷ/",
            groupOrder = 6,
            isLabialized = true,
            availableVowelIds = labiovelarVowelIds,
            phoneticNoteKey = "labiovelar_no_u"
        ),
        SyllableConsonantSpec(
            letterId = "tif_yagw",
            glyph = "ⴳⵯ",
            name = "yagw",
            latinAid = "gʷ",
            arabicAid = "ڭْو",
            ipa = "/ɡʷ/",
            groupOrder = 6,
            isLabialized = true,
            availableVowelIds = labiovelarVowelIds,
            phoneticNoteKey = "labiovelar_no_u"
        )
    )

    private data class AttestedHint(
        val wordIds: List<String>,
        val ipaOverride: String? = null,
        val phoneticNoteKey: String? = null
    )

    /** Real word attestations and narrow phonetic realizations (e.g. emphatic vowel backing). */
    private val hints: Map<Pair<String, String>, AttestedHint> = mapOf(
        ("tif_yab" to "tif_ya") to AttestedHint(listOf("ex_baba")),
        ("tif_yam" to "tif_ya") to AttestedHint(listOf("ex_aman")),
        ("tif_yat" to "tif_ya") to AttestedHint(listOf("ex_tammnt")),
        ("tif_yat" to "tif_yi") to AttestedHint(listOf("ex_tit")),
        ("tif_yad" to "tif_yi") to AttestedHint(listOf("ex_agadir")),
        ("tif_yas" to "tif_yu") to AttestedHint(listOf("ex_souss")),
        ("tif_yaz" to "tif_yu") to AttestedHint(listOf("ex_azul")),
        ("tif_yaf" to "tif_yu") to AttestedHint(listOf("ex_afus")),
        ("tif_yaw" to "tif_ya") to AttestedHint(listOf("ex_awal")),
        ("tif_yag" to "tif_ya") to AttestedHint(listOf("ex_agadir", "ex_argaz")),
        // Emphatic pharyngeal vowel coloring (orthography stays ⴰ/ⵉ/ⵓ, pronunciation lowers/backs)
        ("tif_yatt" to "tif_ya") to AttestedHint(emptyList(), "/tˤɑˤ/", "emphatic_a"),
        ("tif_yatt" to "tif_yi") to AttestedHint(emptyList(), "/tˤeˤ/", "emphatic_i"),
        ("tif_yatt" to "tif_yu") to AttestedHint(emptyList(), "/tˤoˤ/", "emphatic_u"),
        ("tif_yadd" to "tif_ya") to AttestedHint(emptyList(), "/dˤɑˤ/", "emphatic_a"),
        ("tif_yadd" to "tif_yi") to AttestedHint(emptyList(), "/dˤeˤ/", "emphatic_i"),
        ("tif_yadd" to "tif_yu") to AttestedHint(emptyList(), "/dˤoˤ/", "emphatic_u"),
        // Labiovelars
        ("tif_yakw" to "tif_ya") to AttestedHint(emptyList(), "/kʷa/", "labiovelar_no_u"),
        ("tif_yakw" to "tif_yi") to AttestedHint(emptyList(), "/kʷi/", "labiovelar_no_u"),
        ("tif_yagw" to "tif_ya") to AttestedHint(emptyList(), "/ɡʷa/", "labiovelar_no_u"),
        ("tif_yagw" to "tif_yi") to AttestedHint(emptyList(), "/ɡʷi/", "labiovelar_no_u")
    )

    private fun buildArabicSyllable(cArabic: String, vowelId: String): String = when (vowelId) {
        "tif_ya" -> "${cArabic}ا"
        "tif_yi" -> "${cArabic}ي"
        "tif_yu" -> "${cArabic}و"
        else -> cArabic
    }

    val syllables: List<SyllableItem> by lazy {
        val vowelById = vowels.associateBy { it.letterId }
        val result = mutableListOf<SyllableItem>()

        for (c in consonants) {
            val level = when (c.groupOrder) {
                1 -> SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE
                2 -> SyllableDifficultyLevel.LEVEL_3_RECOGNIZE
                3 -> SyllableDifficultyLevel.LEVEL_4_LISTEN
                4 -> SyllableDifficultyLevel.LEVEL_5_SEQUENCES
                else -> SyllableDifficultyLevel.LEVEL_6_WORDS
            }
            for (vid in c.availableVowelIds) {
                val v = vowelById[vid] ?: continue
                val hint = hints[c.letterId to vid]
                val rawC = c.ipa.trim('/')
                val rawV = v.ipa.trim('/')
                val ipa = hint?.ipaOverride ?: "/$rawC$rawV/"
                val latin = "${c.latinAid}${v.latinAid}"
                val status = if (!hint?.wordIds.isNullOrEmpty()) {
                    SyllableValidationStatus.ATTESTED_IN_WORD
                } else {
                    SyllableValidationStatus.REFERENCE_DRAFT
                }
                result.add(
                    SyllableItem(
                        id = "syl_${c.letterId.removePrefix("tif_")}_${v.letterId.removePrefix("tif_")}",
                        chapterId = CHAPTER_ID,
                        consonantId = c.letterId,
                        vowelId = v.letterId,
                        consonantGlyph = c.glyph,
                        vowelGlyph = v.glyph,
                        tifinagh = c.glyph + v.glyph,
                        latinTransliteration = latin,
                        arabicAid = buildArabicSyllable(c.arabicAid, v.letterId),
                        ipa = ipa,
                        spokenCue = "$latin, ${c.name} plus ${v.name}",
                        audioAssetId = "native_syl_${c.letterId.removePrefix("tif_")}_${v.letterId.removePrefix("tif_")}",
                        audioStatus = SyllableAudioStatus.REFERENCE_CUE,
                        validationStatus = status,
                        difficultyLevel = level,
                        attestedWordIds = hint?.wordIds ?: emptyList(),
                        phoneticNoteKey = hint?.phoneticNoteKey ?: c.phoneticNoteKey
                    )
                )
            }
        }
        result
    }

    /**
     * Level 5 reading sequences — strictly derived from attested words or clean
     * repeated CV fluency drills clearly marked as sound practice (no invented words).
     */
    val sequences: List<SyllableSequence> = listOf(
        SyllableSequence(
            id = "seq_baba",
            chapterId = CHAPTER_ID,
            syllableIds = listOf("syl_yab_ya", "syl_yab_ya"),
            displayChunks = listOf("ⴱⴰ", "ⴱⴰ"),
            latinReading = "ba · ba → baba",
            ipa = "/baba/",
            linkedWordId = "ex_baba",
            noteKey = "seq_word_baba"
        ),
        SyllableSequence(
            id = "seq_babi",
            chapterId = CHAPTER_ID,
            syllableIds = listOf("syl_yab_ya", "syl_yab_yi", "syl_yab_yu"),
            displayChunks = listOf("ⴱⴰ", "ⴱⵉ", "ⴱⵓ"),
            latinReading = "ba · bi · bu",
            ipa = "/ba bi bu/",
            linkedWordId = null,
            noteKey = "seq_drill_only"
        ),
        SyllableSequence(
            id = "seq_mami",
            chapterId = CHAPTER_ID,
            syllableIds = listOf("syl_yam_ya", "syl_yam_yi", "syl_yam_yu"),
            displayChunks = listOf("ⵎⴰ", "ⵎⵉ", "ⵎⵓ"),
            latinReading = "ma · mi · mu",
            ipa = "/ma mi mu/",
            linkedWordId = null,
            noteKey = "seq_drill_only"
        ),
        SyllableSequence(
            id = "seq_nani",
            chapterId = CHAPTER_ID,
            syllableIds = listOf("syl_yan_ya", "syl_yan_yi", "syl_yan_yu"),
            displayChunks = listOf("ⵏⴰ", "ⵏⵉ", "ⵏⵓ"),
            latinReading = "na · ni · nu",
            ipa = "/na ni nu/",
            linkedWordId = null,
            noteKey = "seq_drill_only"
        ),
        SyllableSequence(
            id = "seq_aman",
            chapterId = CHAPTER_ID,
            syllableIds = listOf("syl_yam_ya"),
            displayChunks = listOf("ⴰ", "ⵎⴰ", "ⵏ"),
            latinReading = "a · ma · n → aman",
            ipa = "/aman/",
            linkedWordId = "ex_aman",
            noteKey = "seq_word_aman"
        ),
        SyllableSequence(
            id = "seq_azul",
            chapterId = CHAPTER_ID,
            syllableIds = listOf("syl_yaz_yu"),
            displayChunks = listOf("ⴰ", "ⵣⵓ", "ⵍ"),
            latinReading = "a · zu · l → azul",
            ipa = "/azul/",
            linkedWordId = "ex_azul",
            noteKey = "seq_word_azul"
        ),
        SyllableSequence(
            id = "seq_agadir",
            chapterId = CHAPTER_ID,
            syllableIds = listOf("syl_yag_ya", "syl_yad_yi"),
            displayChunks = listOf("ⴰ", "ⴳⴰ", "ⴷⵉ", "ⵔ"),
            latinReading = "a · ga · di · r → Agadir",
            ipa = "/aɡadir/",
            linkedWordId = "ex_agadir",
            noteKey = "seq_word_agadir"
        )
    )

    /**
     * Level 6 word bridges — every word already exists in TifinaghAlphabetData.exampleWords.
     */
    val wordBridges: List<SyllableWordBridge> = listOf(
        SyllableWordBridge(
            id = "wb_baba",
            chapterId = CHAPTER_ID,
            exampleWordId = "ex_baba",
            chunks = listOf("ⴱⴰ", "ⴱⴰ"),
            chunkReadings = listOf("ba", "ba"),
            syllableIds = listOf("syl_yab_ya")
        ),
        SyllableWordBridge(
            id = "wb_aman",
            chapterId = CHAPTER_ID,
            exampleWordId = "ex_aman",
            chunks = listOf("ⴰ", "ⵎⴰ", "ⵏ"),
            chunkReadings = listOf("a", "ma", "n"),
            syllableIds = listOf("syl_yam_ya")
        ),
        SyllableWordBridge(
            id = "wb_azul",
            chapterId = CHAPTER_ID,
            exampleWordId = "ex_azul",
            chunks = listOf("ⴰ", "ⵣⵓ", "ⵍ"),
            chunkReadings = listOf("a", "zu", "l"),
            syllableIds = listOf("syl_yaz_yu")
        ),
        SyllableWordBridge(
            id = "wb_afus",
            chapterId = CHAPTER_ID,
            exampleWordId = "ex_afus",
            chunks = listOf("ⴰ", "ⴼⵓ", "ⵙ"),
            chunkReadings = listOf("a", "fu", "s"),
            syllableIds = listOf("syl_yaf_yu")
        ),
        SyllableWordBridge(
            id = "wb_awal",
            chapterId = CHAPTER_ID,
            exampleWordId = "ex_awal",
            chunks = listOf("ⴰ", "ⵡⴰ", "ⵍ"),
            chunkReadings = listOf("a", "wa", "l"),
            syllableIds = listOf("syl_yaw_ya")
        ),
        SyllableWordBridge(
            id = "wb_agadir",
            chapterId = CHAPTER_ID,
            exampleWordId = "ex_agadir",
            chunks = listOf("ⴰ", "ⴳⴰ", "ⴷⵉ", "ⵔ"),
            chunkReadings = listOf("a", "ga", "di", "r"),
            syllableIds = listOf("syl_yag_ya", "syl_yad_yi")
        ),
        SyllableWordBridge(
            id = "wb_tit",
            chapterId = CHAPTER_ID,
            exampleWordId = "ex_tit",
            chunks = listOf("ⵜⵉ", "ⵟ"),
            chunkReadings = listOf("ti", "ṭ"),
            syllableIds = listOf("syl_yat_yi")
        ),
        SyllableWordBridge(
            id = "wb_souss",
            chapterId = CHAPTER_ID,
            exampleWordId = "ex_souss",
            chunks = listOf("ⵙⵓ", "ⵙ"),
            chunkReadings = listOf("su", "s"),
            syllableIds = listOf("syl_yas_yu")
        )
    )
}
