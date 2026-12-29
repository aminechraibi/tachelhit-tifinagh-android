package com.example.data.content

import com.example.domain.model.BatchInfo
import com.example.domain.model.ExampleWord
import com.example.domain.model.LearningItem
import com.example.domain.model.LetterCategory

/**
 * Data-driven Chapter 1 dataset using the 33-letter IRCAM Neo-Tifinagh standard.
 * Examples represent widely attested Souss/Agadir Tachelhit vocabulary and are
 * transparently tagged as reference drafts pending formal native-speaker audio packs.
 */
object TifinaghAlphabetData {

    const val CHAPTER_ID = "ch1_alphabet"

    val batches: List<BatchInfo> = listOf(
        BatchInfo(
            id = 1,
            title = "First Vowels & Anchors",
            subtitle = "Three core vowels plus M and N — enough to read your first words.",
            letterIds = listOf("tif_ya", "tif_yi", "tif_yu", "tif_yam", "tif_yan")
        ),
        BatchInfo(
            id = 2,
            title = "Everyday Consonants",
            subtitle = "Five common stops and liquids you hear in almost every sentence.",
            letterIds = listOf("tif_yab", "tif_yat", "tif_yad", "tif_yal", "tif_yar")
        ),
        BatchInfo(
            id = 3,
            title = "Fricatives & the Yaz",
            subtitle = "Meet S, F, W, Y, and the iconic Amazigh letter ⵣ (yaz).",
            letterIds = listOf("tif_yas", "tif_yaf", "tif_yaz", "tif_yaw", "tif_yay")
        ),
        BatchInfo(
            id = 4,
            title = "Stops, Schwa & Soft Sounds",
            subtitle = "Add K, G, the quiet schwa ⴻ, plus SH and ZH.",
            letterIds = listOf("tif_yak", "tif_yag", "tif_yey", "tif_yash", "tif_yazh")
        ),
        BatchInfo(
            id = 5,
            title = "Emphatic Pairs",
            subtitle = "Deep, resonant cousins of T, D, S, R, and Z used across Tachelhit.",
            letterIds = listOf("tif_yatt", "tif_yadd", "tif_yass", "tif_yarr", "tif_yazz")
        ),
        BatchInfo(
            id = 6,
            title = "Back & Throat Sounds",
            subtitle = "Six characteristic sounds articulated further back in the mouth and throat.",
            letterIds = listOf("tif_yah", "tif_yahh", "tif_yaa", "tif_yakh", "tif_yagh", "tif_yaq")
        ),
        BatchInfo(
            id = 7,
            title = "Labiovelar Digraphs",
            subtitle = "Rounded Kʷ and Gʷ marked with the labialization modifier ⵯ.",
            letterIds = listOf("tif_yakw", "tif_yagw")
        )
    )

    val exampleWords: List<ExampleWord> = listOf(
        ExampleWord(
            id = "ex_aman",
            tifinagh = "ⴰⵎⴰⵏ",
            latinAid = "aman",
            arabicAid = "أمان",
            meaning = "water",
            letterIds = listOf("tif_ya", "tif_yam", "tif_ya", "tif_yan")
        ),
        ExampleWord(
            id = "ex_immi",
            tifinagh = "ⵉⵎⵎⵉ",
            latinAid = "immi",
            arabicAid = "إمّي",
            meaning = "my mother",
            letterIds = listOf("tif_yi", "tif_yam", "tif_yam", "tif_yi")
        ),
        ExampleWord(
            id = "ex_baba",
            tifinagh = "ⴱⴰⴱⴰ",
            latinAid = "baba",
            arabicAid = "بابا",
            meaning = "my father",
            letterIds = listOf("tif_yab", "tif_ya", "tif_yab", "tif_ya")
        ),
        ExampleWord(
            id = "ex_azul",
            tifinagh = "ⴰⵣⵓⵍ",
            latinAid = "azul",
            arabicAid = "أزول",
            meaning = "hello / peace",
            letterIds = listOf("tif_ya", "tif_yaz", "tif_yu", "tif_yal")
        ),
        ExampleWord(
            id = "ex_tit",
            tifinagh = "ⵜⵉⵟ",
            latinAid = "tiṭ",
            arabicAid = "تيط",
            meaning = "eye",
            letterIds = listOf("tif_yat", "tif_yi", "tif_yatt")
        ),
        ExampleWord(
            id = "ex_awal",
            tifinagh = "ⴰⵡⴰⵍ",
            latinAid = "awal",
            arabicAid = "أوال",
            meaning = "word / speech",
            letterIds = listOf("tif_ya", "tif_yaw", "tif_ya", "tif_yal")
        ),
        ExampleWord(
            id = "ex_ul",
            tifinagh = "ⵓⵍ",
            latinAid = "ul",
            arabicAid = "أول",
            meaning = "heart",
            letterIds = listOf("tif_yu", "tif_yal")
        ),
        ExampleWord(
            id = "ex_afus",
            tifinagh = "ⴰⴼⵓⵙ",
            latinAid = "afus",
            arabicAid = "أفوس",
            meaning = "hand",
            letterIds = listOf("tif_ya", "tif_yaf", "tif_yu", "tif_yas")
        ),
        ExampleWord(
            id = "ex_tammnt",
            tifinagh = "ⵜⴰⵎⵎⵏⵜ",
            latinAid = "tammnt",
            arabicAid = "تامّنت",
            meaning = "honey",
            letterIds = listOf("tif_yat", "tif_ya", "tif_yam", "tif_yam", "tif_yan", "tif_yat")
        ),
        ExampleWord(
            id = "ex_argaz",
            tifinagh = "ⴰⵔⴳⴰⵣ",
            latinAid = "argaz",
            arabicAid = "أرڭاز",
            meaning = "man",
            letterIds = listOf("tif_ya", "tif_yar", "tif_yag", "tif_ya", "tif_yaz")
        ),
        ExampleWord(
            id = "ex_agadir",
            tifinagh = "ⴰⴳⴰⴷⵉⵔ",
            latinAid = "Agadir",
            arabicAid = "أڭادير",
            meaning = "granary / city of Agadir",
            letterIds = listOf("tif_ya", "tif_yag", "tif_ya", "tif_yad", "tif_yi", "tif_yar")
        ),
        ExampleWord(
            id = "ex_id",
            tifinagh = "ⵉⴹ",
            latinAid = "iḍ",
            arabicAid = "إض",
            meaning = "night",
            letterIds = listOf("tif_yi", "tif_yadd")
        ),
        ExampleWord(
            id = "ex_ayyur",
            tifinagh = "ⴰⵢⵢⵓⵔ",
            latinAid = "ayyur",
            arabicAid = "أيّور",
            meaning = "moon / month",
            letterIds = listOf("tif_ya", "tif_yay", "tif_yay", "tif_yu", "tif_yar")
        ),
        ExampleWord(
            id = "ex_souss",
            tifinagh = "ⵙⵓⵙ",
            latinAid = "Sus",
            arabicAid = "سوس",
            meaning = "Souss region",
            letterIds = listOf("tif_yas", "tif_yu", "tif_yas")
        )
    )

    private fun ex(vararg ids: String): List<ExampleWord> =
        ids.mapNotNull { id -> exampleWords.find { it.id == id } }

    val letters: List<LearningItem> = listOf(
        // --- Batch 1: First Vowels & Anchors ---
        LearningItem(
            id = "tif_ya", chapterId = CHAPTER_ID, batchId = 1, order = 1,
            glyph = "ⴰ", unicodeHex = "U+2D30", name = "ya", ipa = "/a/",
            latinAid = "a", arabicAid = "أ / ا", spokenCue = "ya, as in father",
            category = LetterCategory.VOWEL,
            articulationTitle = "Open vowel — central",
            articulationCue = "Open your mouth comfortably with your tongue resting flat and low, like the 'a' in 'father' or 'calm'.",
            tip = "The single dot ⴰ is the simplest letter in Tifinagh and appears in dozens of everyday words like aman (water).",
            contrastIds = listOf("tif_yu", "tif_yi"),
            strokes = TifinaghStrokesData.strokesFor("tif_ya"),
            examples = ex("ex_aman", "ex_awal")
        ),
        LearningItem(
            id = "tif_yi", chapterId = CHAPTER_ID, batchId = 1, order = 2,
            glyph = "ⵉ", unicodeHex = "U+2D49", name = "yi", ipa = "/i/",
            latinAid = "i", arabicAid = "إ / ي", spokenCue = "yi, like ee in see",
            category = LetterCategory.VOWEL,
            articulationTitle = "High front vowel",
            articulationCue = "Raise the front of your tongue high toward the roof of your mouth with relaxed spread lips, like 'ee' in 'see'.",
            tip = "Picture a slender curved reed bending lightly to the right.",
            contrastIds = listOf("tif_ya", "tif_yan"),
            strokes = TifinaghStrokesData.strokesFor("tif_yi"),
            examples = ex("ex_immi", "ex_agadir")
        ),
        LearningItem(
            id = "tif_yu", chapterId = CHAPTER_ID, batchId = 1, order = 3,
            glyph = "ⵓ", unicodeHex = "U+2D53", name = "yu", ipa = "/u/",
            latinAid = "u", arabicAid = "أو / و", spokenCue = "yu, like oo in moon",
            category = LetterCategory.VOWEL,
            articulationTitle = "High back rounded vowel",
            articulationCue = "Round your lips tightly and pull the back of your tongue high, like 'oo' in 'moon' (short and clean).",
            tip = "Keep it distinct from ⵔ (yar), which is a larger consonant ring.",
            contrastIds = listOf("tif_yar", "tif_ya"),
            strokes = TifinaghStrokesData.strokesFor("tif_yu"),
            examples = ex("ex_ul", "ex_azul")
        ),
        LearningItem(
            id = "tif_yam", chapterId = CHAPTER_ID, batchId = 1, order = 4,
            glyph = "ⵎ", unicodeHex = "U+2D4E", name = "yam", ipa = "/m/",
            latinAid = "m", arabicAid = "م", spokenCue = "yam, sound m",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Bilabial nasal (voiced)",
            articulationCue = "Close both lips gently and hum the air through your nose — just like 'm' in 'moon'.",
            tip = "Think of an open square bracket embracing the sound 'm'.",
            contrastIds = listOf("tif_yan", "tif_yal"),
            strokes = TifinaghStrokesData.strokesFor("tif_yam"),
            examples = ex("ex_aman", "ex_immi")
        ),
        LearningItem(
            id = "tif_yan", chapterId = CHAPTER_ID, batchId = 1, order = 5,
            glyph = "ⵏ", unicodeHex = "U+2D4F", name = "yan", ipa = "/n/",
            latinAid = "n", arabicAid = "ن", spokenCue = "yan, sound n",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Alveolar nasal (voiced)",
            articulationCue = "Touch the tip of your tongue behind your upper front teeth and let air flow through your nose.",
            tip = "One straight vertical pillar = ⵏ (yan). Two vertical pillars = ⵍ (yal)!",
            contrastIds = listOf("tif_yal", "tif_yam"),
            strokes = TifinaghStrokesData.strokesFor("tif_yan"),
            examples = ex("ex_aman", "ex_tammnt")
        ),

        // --- Batch 2: Everyday Consonants ---
        LearningItem(
            id = "tif_yab", chapterId = CHAPTER_ID, batchId = 2, order = 6,
            glyph = "ⴱ", unicodeHex = "U+2D31", name = "yab", ipa = "/b/",
            latinAid = "b", arabicAid = "ب", spokenCue = "yab, sound b",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Bilabial stop (voiced)",
            articulationCue = "Close both lips, build brief air pressure, and release with voice vibrating in your throat.",
            tip = "Notice how Tachelhit keeps a crisp /b/ sound in words like baba (my father).",
            contrastIds = listOf("tif_yaf", "tif_yam"),
            strokes = TifinaghStrokesData.strokesFor("tif_yab"),
            examples = ex("ex_baba")
        ),
        LearningItem(
            id = "tif_yat", chapterId = CHAPTER_ID, batchId = 2, order = 7,
            glyph = "ⵜ", unicodeHex = "U+2D5C", name = "yat", ipa = "/t/",
            latinAid = "t", arabicAid = "ت", spokenCue = "yat, sound t",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Dental/alveolar stop (unvoiced)",
            articulationCue = "Tap your tongue tip cleanly behind your upper teeth without vibrating your throat.",
            tip = "The classic plus sign (+) marks feminine nouns and verbs throughout Tachelhit!",
            contrastIds = listOf("tif_yatt", "tif_yad"),
            strokes = TifinaghStrokesData.strokesFor("tif_yat"),
            examples = ex("ex_tammnt", "ex_tit")
        ),
        LearningItem(
            id = "tif_yad", chapterId = CHAPTER_ID, batchId = 2, order = 8,
            glyph = "ⴷ", unicodeHex = "U+2D37", name = "yad", ipa = "/d/",
            latinAid = "d", arabicAid = "د", spokenCue = "yad, sound d",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Alveolar stop (voiced)",
            articulationCue = "Same tongue placement as ⵜ (yat), but turn your voice on as you release.",
            tip = "Compare the plain light ⴷ (d) with its deeper emphatic partner ⴹ (ḍ).",
            contrastIds = listOf("tif_yadd", "tif_yat"),
            strokes = TifinaghStrokesData.strokesFor("tif_yad"),
            examples = ex("ex_agadir")
        ),
        LearningItem(
            id = "tif_yal", chapterId = CHAPTER_ID, batchId = 2, order = 9,
            glyph = "ⵍ", unicodeHex = "U+2D4D", name = "yal", ipa = "/l/",
            latinAid = "l", arabicAid = "ل", spokenCue = "yal, sound l",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Alveolar lateral (voiced)",
            articulationCue = "Rest your tongue tip behind your upper teeth while letting air flow softly past both sides.",
            tip = "Two parallel vertical lines = two sides of the tongue for 'l'!",
            contrastIds = listOf("tif_yan", "tif_yar"),
            strokes = TifinaghStrokesData.strokesFor("tif_yal"),
            examples = ex("ex_azul", "ex_awal")
        ),
        LearningItem(
            id = "tif_yar", chapterId = CHAPTER_ID, batchId = 2, order = 10,
            glyph = "ⵔ", unicodeHex = "U+2D54", name = "yar", ipa = "/r/",
            latinAid = "r", arabicAid = "ر", spokenCue = "yar, tapped r",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Alveolar tap / trill",
            articulationCue = "Give the tip of your tongue a quick, light tap against the ridge behind your upper teeth.",
            tip = "A clean open circle ⵔ — add a base bar and you get emphatic ⵕ (yarr).",
            contrastIds = listOf("tif_yarr", "tif_yu", "tif_yas"),
            strokes = TifinaghStrokesData.strokesFor("tif_yar"),
            examples = ex("ex_argaz", "ex_agadir")
        ),

        // --- Batch 3: Fricatives & the Yaz ---
        LearningItem(
            id = "tif_yas", chapterId = CHAPTER_ID, batchId = 3, order = 11,
            glyph = "ⵙ", unicodeHex = "U+2D59", name = "yas", ipa = "/s/",
            latinAid = "s", arabicAid = "س", spokenCue = "yas, sound s",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Alveolar fricative (unvoiced)",
            articulationCue = "Push a crisp narrow stream of air between your tongue tip and upper ridge without voicing.",
            tip = "Think of a bright light circle with a sharp dot center: S for Souss (ⵙⵓⵙ).",
            contrastIds = listOf("tif_yass", "tif_yar", "tif_yaq"),
            strokes = TifinaghStrokesData.strokesFor("tif_yas"),
            examples = ex("ex_souss", "ex_afus")
        ),
        LearningItem(
            id = "tif_yaf", chapterId = CHAPTER_ID, batchId = 3, order = 12,
            glyph = "ⴼ", unicodeHex = "U+2D3C", name = "yaf", ipa = "/f/",
            latinAid = "f", arabicAid = "ف", spokenCue = "yaf, sound f",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Labiodental fricative (unvoiced)",
            articulationCue = "Rest your upper teeth gently on your lower lip and blow steady air.",
            tip = "It looks like a compass rose pointing in all four directions.",
            contrastIds = listOf("tif_yab", "tif_yaw"),
            strokes = TifinaghStrokesData.strokesFor("tif_yaf"),
            examples = ex("ex_afus")
        ),
        LearningItem(
            id = "tif_yaz", chapterId = CHAPTER_ID, batchId = 3, order = 13,
            glyph = "ⵣ", unicodeHex = "U+2D63", name = "yaz", ipa = "/z/",
            latinAid = "z", arabicAid = "ز", spokenCue = "yaz, sound z",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Alveolar fricative (voiced)",
            articulationCue = "Same crisp airflow as ⵙ (yas), but add steady voice vibration.",
            tip = "The iconic emblem of Amazigh identity — appears in azul (hello) and argaz (man).",
            contrastIds = listOf("tif_yazz", "tif_yas"),
            strokes = TifinaghStrokesData.strokesFor("tif_yaz"),
            examples = ex("ex_azul", "ex_argaz")
        ),
        LearningItem(
            id = "tif_yaw", chapterId = CHAPTER_ID, batchId = 3, order = 14,
            glyph = "ⵡ", unicodeHex = "U+2D61", name = "yaw", ipa = "/w/",
            latinAid = "w", arabicAid = "و", spokenCue = "yaw, sound w",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Labial-velar approximant",
            articulationCue = "Round your lips as if starting 'oo' and glide smoothly into the following vowel.",
            tip = "Notice how its shape echoes a gentle wave, just like awal (word).",
            contrastIds = listOf("tif_yu", "tif_yay"),
            strokes = TifinaghStrokesData.strokesFor("tif_yaw"),
            examples = ex("ex_awal")
        ),
        LearningItem(
            id = "tif_yay", chapterId = CHAPTER_ID, batchId = 3, order = 15,
            glyph = "ⵢ", unicodeHex = "U+2D62", name = "yay", ipa = "/j/",
            latinAid = "y", arabicAid = "ي", spokenCue = "yay, like y in yes",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Palatal approximant",
            articulationCue = "Start with the tongue near the 'ee' position and glide smoothly like 'y' in 'yes'.",
            tip = "In ayyur (moon), doubling ⵢⵢ holds the glide longer for natural rhythm.",
            contrastIds = listOf("tif_yi", "tif_yaw"),
            strokes = TifinaghStrokesData.strokesFor("tif_yay"),
            examples = ex("ex_ayyur")
        ),

        // --- Batch 4: Stops, Schwa & Soft Sounds ---
        LearningItem(
            id = "tif_yak", chapterId = CHAPTER_ID, batchId = 4, order = 16,
            glyph = "ⴽ", unicodeHex = "U+2D3D", name = "yak", ipa = "/k/",
            latinAid = "k", arabicAid = "ك", spokenCue = "yak, sound k",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Velar stop (unvoiced)",
            articulationCue = "Lift the back of your tongue against the soft palate and release cleanly without voicing.",
            tip = "Compare plain ⴽ (k) with rounded ⴽⵯ (kʷ) from Batch 7.",
            contrastIds = listOf("tif_yakw", "tif_yag"),
            strokes = TifinaghStrokesData.strokesFor("tif_yak"),
            examples = ex("ex_agadir")
        ),
        LearningItem(
            id = "tif_yag", chapterId = CHAPTER_ID, batchId = 4, order = 17,
            glyph = "ⴳ", unicodeHex = "U+2D33", name = "yag", ipa = "/ɡ/",
            latinAid = "g", arabicAid = "ڭ / گ", spokenCue = "yag, hard g as in go",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Velar stop (voiced)",
            articulationCue = "Same position as ⴽ (k), with voicing — always hard 'g' as in 'go' or 'Agadir'.",
            tip = "Found in both argaz (man) and the city name Agadir (ⴰⴳⴰⴷⵉⵔ).",
            contrastIds = listOf("tif_yagw", "tif_yazh", "tif_yak"),
            strokes = TifinaghStrokesData.strokesFor("tif_yag"),
            examples = ex("ex_agadir", "ex_argaz")
        ),
        LearningItem(
            id = "tif_yey", chapterId = CHAPTER_ID, batchId = 4, order = 18,
            glyph = "ⴻ", unicodeHex = "U+2D3B", name = "yey", ipa = "/ə/",
            latinAid = "e", arabicAid = "ـْ / حركة خفيفة", spokenCue = "yey, short neutral schwa",
            category = LetterCategory.VOWEL,
            articulationTitle = "Neutral central vowel (schwa)",
            articulationCue = "A very brief, relaxed vowel sound — like the unstressed 'a' in 'sofa'.",
            tip = "Tachelhit often clusters consonants without needing to write ⴻ; IRCAM marks it only when helpful.",
            contrastIds = listOf("tif_ya", "tif_yi"),
            strokes = TifinaghStrokesData.strokesFor("tif_yey"),
            examples = ex("ex_tammnt")
        ),
        LearningItem(
            id = "tif_yash", chapterId = CHAPTER_ID, batchId = 4, order = 19,
            glyph = "ⵛ", unicodeHex = "U+2D5B", name = "yash", ipa = "/ʃ/",
            latinAid = "c / sh", arabicAid = "ش", spokenCue = "yash, sound sh",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Postalveolar fricative (unvoiced)",
            articulationCue = "Pull your tongue slightly back from 's' and gently round your lips, like 'sh' in 'shell'.",
            tip = "In Latin Amazigh transcription, this sound is often written 'c' (as in Tachelhit: Tacelḥit).",
            contrastIds = listOf("tif_yas", "tif_yazh"),
            strokes = TifinaghStrokesData.strokesFor("tif_yash"),
            examples = ex("ex_souss")
        ),
        LearningItem(
            id = "tif_yazh", chapterId = CHAPTER_ID, batchId = 4, order = 20,
            glyph = "ⵊ", unicodeHex = "U+2D4A", name = "yazh", ipa = "/ʒ/",
            latinAid = "j", arabicAid = "ج / ژ", spokenCue = "yazh, soft s as in measure",
            category = LetterCategory.CONSONANT,
            articulationTitle = "Postalveolar fricative (voiced)",
            articulationCue = "Same tongue shape as 'sh', adding smooth voice — like the 's' in 'measure' or French 'j'.",
            tip = "Soft and flowing, never hard like English 'dge' unless doubled in specific words.",
            contrastIds = listOf("tif_yash", "tif_yag"),
            strokes = TifinaghStrokesData.strokesFor("tif_yazh"),
            examples = ex("ex_argaz")
        ),

        // --- Batch 5: Emphatic Pairs ---
        LearningItem(
            id = "tif_yatt", chapterId = CHAPTER_ID, batchId = 5, order = 21,
            glyph = "ⵟ", unicodeHex = "U+2D5E", name = "yatt", ipa = "/tˤ/",
            latinAid = "ṭ", arabicAid = "ط", spokenCue = "yatt, emphatic deep t",
            category = LetterCategory.EMPHATIC,
            articulationTitle = "Emphatic alveolar stop (unvoiced)",
            articulationCue = "Say 't' while lowering the body of your tongue and gently tightening the back of your throat for a deeper resonance.",
            tip = "Hear the difference: ⵜ (yat) sounds bright; ⵟ (yatt) sounds deeper and gives neighboring vowels a warm dark tone.",
            contrastIds = listOf("tif_yat", "tif_yadd"),
            strokes = TifinaghStrokesData.strokesFor("tif_yatt"),
            examples = ex("ex_tit")
        ),
        LearningItem(
            id = "tif_yadd", chapterId = CHAPTER_ID, batchId = 5, order = 22,
            glyph = "ⴹ", unicodeHex = "U+2D39", name = "yadd", ipa = "/dˤ/",
            latinAid = "ḍ", arabicAid = "ض", spokenCue = "yadd, emphatic deep d",
            category = LetterCategory.EMPHATIC,
            articulationTitle = "Emphatic alveolar stop (voiced)",
            articulationCue = "Start with ⴷ (d) and pull the root of your tongue gently back to create a full, resonant 'ḍ'.",
            tip = "Appears in iḍ (night, ⵉⴹ) — notice how it deepens the vowel before it.",
            contrastIds = listOf("tif_yad", "tif_yatt"),
            strokes = TifinaghStrokesData.strokesFor("tif_yadd"),
            examples = ex("ex_id")
        ),
        LearningItem(
            id = "tif_yass", chapterId = CHAPTER_ID, batchId = 5, order = 23,
            glyph = "ⵚ", unicodeHex = "U+2D5A", name = "yass", ipa = "/sˤ/",
            latinAid = "ṣ", arabicAid = "ص", spokenCue = "yass, emphatic deep s",
            category = LetterCategory.EMPHATIC,
            articulationTitle = "Emphatic alveolar fricative (unvoiced)",
            articulationCue = "Say 's' while keeping the back of your tongue pulled low and slightly back.",
            tip = "The base bar beneath the circle signals the heavier emphatic partner of ⵙ.",
            contrastIds = listOf("tif_yas", "tif_yarr"),
            strokes = TifinaghStrokesData.strokesFor("tif_yass"),
            examples = ex("ex_souss")
        ),
        LearningItem(
            id = "tif_yarr", chapterId = CHAPTER_ID, batchId = 5, order = 24,
            glyph = "ⵕ", unicodeHex = "U+2D55", name = "yarr", ipa = "/rˤ/",
            latinAid = "ṛ", arabicAid = "ر مفخمة", spokenCue = "yarr, emphatic deep r",
            category = LetterCategory.EMPHATIC,
            articulationTitle = "Emphatic alveolar tap",
            articulationCue = "Tap your tongue like ⵔ (r), with a deeper throat resonance that colors adjacent vowels.",
            tip = "Pair it visually: ⵔ is light, ⵕ carries a heavy ground bar below.",
            contrastIds = listOf("tif_yar", "tif_yass"),
            strokes = TifinaghStrokesData.strokesFor("tif_yarr"),
            examples = ex("ex_ayyur")
        ),
        LearningItem(
            id = "tif_yazz", chapterId = CHAPTER_ID, batchId = 5, order = 25,
            glyph = "ⵤ", unicodeHex = "U+2D65", name = "yazz", ipa = "/zˤ/",
            latinAid = "ẓ", arabicAid = "ظ / ز مفخمة", spokenCue = "yazz, emphatic deep z",
            category = LetterCategory.EMPHATIC,
            articulationTitle = "Emphatic alveolar fricative (voiced)",
            articulationCue = "Voice a crisp 'z' while pulling the tongue root back for a heavier, darker sound.",
            tip = "Just like ⵣ (yaz) with an emphatic anchor stroke across the center.",
            contrastIds = listOf("tif_yaz", "tif_yass"),
            strokes = TifinaghStrokesData.strokesFor("tif_yazz"),
            examples = ex("ex_azul")
        ),

        // --- Batch 6: Back & Throat Sounds ---
        LearningItem(
            id = "tif_yah", chapterId = CHAPTER_ID, batchId = 6, order = 26,
            glyph = "ⵀ", unicodeHex = "U+2D40", name = "yah", ipa = "/h/",
            latinAid = "h", arabicAid = "ه", spokenCue = "yah, soft airy h",
            category = LetterCategory.BACK_SOUND,
            articulationTitle = "Glottal fricative (soft breath)",
            articulationCue = "Let a relaxed, effortless breath pass out — like English 'h' in 'hello'.",
            tip = "Contrast gentle ⵀ (h) with the stronger pharyngeal whisper ⵃ (ḥ).",
            contrastIds = listOf("tif_yahh", "tif_yaa"),
            strokes = TifinaghStrokesData.strokesFor("tif_yah"),
            examples = ex("ex_aman")
        ),
        LearningItem(
            id = "tif_yahh", chapterId = CHAPTER_ID, batchId = 6, order = 27,
            glyph = "ⵃ", unicodeHex = "U+2D43", name = "yahh", ipa = "/ħ/",
            latinAid = "ḥ", arabicAid = "ح", spokenCue = "yahh, warm pharyngeal h",
            category = LetterCategory.BACK_SOUND,
            articulationTitle = "Pharyngeal fricative (unvoiced)",
            articulationCue = "Breathe warmly as if fogging a cold window, with gentle narrowing in the middle of your throat.",
            tip = "This is the 'ḥ' in Tachelhit (Tacelḥit) — smooth, never scratchy.",
            contrastIds = listOf("tif_yah", "tif_yakh"),
            strokes = TifinaghStrokesData.strokesFor("tif_yahh"),
            examples = ex("ex_awal")
        ),
        LearningItem(
            id = "tif_yaa", chapterId = CHAPTER_ID, batchId = 6, order = 28,
            glyph = "ⵄ", unicodeHex = "U+2D44", name = "yaa", ipa = "/ʕ/",
            latinAid = "ɛ", arabicAid = "ع", spokenCue = "yaa, voiced throat sound",
            category = LetterCategory.BACK_SOUND,
            articulationTitle = "Pharyngeal fricative (voiced)",
            articulationCue = "Hold the same gentle throat shape as ⵃ (ḥ) and turn your voice on smoothly.",
            tip = "It takes a few relaxed sessions to feel comfortable — listen and hum softly.",
            contrastIds = listOf("tif_yahh", "tif_yagh"),
            strokes = TifinaghStrokesData.strokesFor("tif_yaa"),
            examples = ex("ex_aman")
        ),
        LearningItem(
            id = "tif_yakh", chapterId = CHAPTER_ID, batchId = 6, order = 29,
            glyph = "ⵅ", unicodeHex = "U+2D45", name = "yakh", ipa = "/x/",
            latinAid = "x / kh", arabicAid = "خ", spokenCue = "yakh, sound kh",
            category = LetterCategory.BACK_SOUND,
            articulationTitle = "Uvular/velar fricative (unvoiced)",
            articulationCue = "Bring the back of your tongue close to the soft palate and exhale a smooth friction, like 'ch' in Scottish 'loch'.",
            tip = "Easy to spot: a crisp bold X shape! Add voice and you get ⵖ (gh).",
            contrastIds = listOf("tif_yagh", "tif_yahh"),
            strokes = TifinaghStrokesData.strokesFor("tif_yakh"),
            examples = ex("ex_argaz")
        ),
        LearningItem(
            id = "tif_yagh", chapterId = CHAPTER_ID, batchId = 6, order = 30,
            glyph = "ⵖ", unicodeHex = "U+2D56", name = "yagh", ipa = "/ɣ/",
            latinAid = "ɣ / gh", arabicAid = "غ", spokenCue = "yagh, voiced gh",
            category = LetterCategory.BACK_SOUND,
            articulationTitle = "Uvular/velar fricative (voiced)",
            articulationCue = "Same soft back-of-mouth position as ⵅ (kh), adding voice — close to a gentle French 'r'.",
            tip = "A signature Tachelhit sound heard in everyday greetings and nouns.",
            contrastIds = listOf("tif_yakh", "tif_yaq"),
            strokes = TifinaghStrokesData.strokesFor("tif_yagh"),
            examples = ex("ex_agadir")
        ),
        LearningItem(
            id = "tif_yaq", chapterId = CHAPTER_ID, batchId = 6, order = 31,
            glyph = "ⵇ", unicodeHex = "U+2D47", name = "yaq", ipa = "/q/",
            latinAid = "q", arabicAid = "ق", spokenCue = "yaq, deep uvular q",
            category = LetterCategory.BACK_SOUND,
            articulationTitle = "Uvular stop (unvoiced)",
            articulationCue = "Similar to 'k', but place the contact further back against the uvula for a crisp, deeper click.",
            tip = "Keep it unvoiced and firm — distinct from ⴽ (k) and ⵖ (gh).",
            contrastIds = listOf("tif_yak", "tif_yagh"),
            strokes = TifinaghStrokesData.strokesFor("tif_yaq"),
            examples = ex("ex_awal")
        ),

        // --- Batch 7: Labiovelars ---
        LearningItem(
            id = "tif_yakw", chapterId = CHAPTER_ID, batchId = 7, order = 32,
            glyph = "ⴽⵯ", unicodeHex = "U+2D3D+2D6F", name = "yakw", ipa = "/kʷ/",
            latinAid = "kʷ", arabicAid = "كْو", spokenCue = "yakw, rounded kw",
            category = LetterCategory.LABIOVELAR,
            articulationTitle = "Labialized velar stop (unvoiced)",
            articulationCue = "Form a crisp ⴽ (k) while simultaneously rounding your lips slightly into a tiny 'w' release.",
            tip = "The small raised ring ⵯ (U+2D6F) signals lip rounding — it is never read as a separate letter!",
            contrastIds = listOf("tif_yak", "tif_yagw"),
            strokes = TifinaghStrokesData.strokesFor("tif_yakw"),
            examples = ex("ex_awal")
        ),
        LearningItem(
            id = "tif_yagw", chapterId = CHAPTER_ID, batchId = 7, order = 33,
            glyph = "ⴳⵯ", unicodeHex = "U+2D33+2D6F", name = "yagw", ipa = "/ɡʷ/",
            latinAid = "gʷ", arabicAid = "ڭْو", spokenCue = "yagw, rounded gw",
            category = LetterCategory.LABIOVELAR,
            articulationTitle = "Labialized velar stop (voiced)",
            articulationCue = "Produce a hard voiced ⴳ (g) with rounded lips releasing gently into a brief 'w' glide.",
            tip = "Common across Souss Tachelhit! One of the hallmarks of IRCAM's 33-letter inventory.",
            contrastIds = listOf("tif_yag", "tif_yakw"),
            strokes = TifinaghStrokesData.strokesFor("tif_yagw"),
            examples = ex("ex_agadir")
        )
    )
}
