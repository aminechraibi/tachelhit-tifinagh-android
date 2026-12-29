package com.example.ui.i18n

import com.example.domain.model.AppLanguage
import com.example.domain.model.SyllableActivityKind
import com.example.domain.model.SyllableDifficultyLevel

data class SyllableActivityMeta(
    val title: String,
    val subtitle: String,
    val instruction: String
)

data class SyllableUiCopy(
    val screenTitle: String,
    val screenSubtitle: String,
    val heroBadge: String,
    val heroProgressSuffix: String,
    val labTitle: String,
    val labSubtitle: String,
    val selectConsonantLabel: String,
    val selectVowelLabel: String,
    val unavailableCombinationNote: String,
    val orthographyLabel: String,
    val pronunciationLabel: String,
    val referenceAudioNotice: String,
    val nativeVerifiedBadge: String,
    val attestedWordBadge: String,
    val draftStatusBadge: String,
    val practiceThisBtn: String,
    val activitiesTitle: String,
    val activitiesSubtitle: String,
    val levelsTitle: String,
    val levelsSubtitle: String,
    val levelLabelPrefix: String,
    val levelLockedHint: String,
    val sequencesTitle: String,
    val sequencesSubtitle: String,
    val drillOnlyTag: String,
    val wordBridgeTitle: String,
    val wordBridgeSubtitle: String,
    val linguisticNoteTitle: String,
    val linguisticNoteBody: String,
    val schwaNote: String,
    val emphaticNote: String,
    val labiovelarNote: String,
    val startDiscoverBtn: String,
    val nextLabel: String,
    val finishLabel: String,
    val retryLabel: String,
    val revealAidLabel: String,
    val hideAidLabel: String,
    val listenPrompt: String,
    val watchCarefully: String,
    val whichSyllableWasShown: String,
    val buildTargetPrompt: (latin: String, ipa: String) -> String,
    val checkCombinationBtn: String,
    val clearBtn: String,
    val correctMsg: (tifinagh: String, reading: String) -> String,
    val tryAgainMsg: (expected: String) -> String,
    val memoryPairsFound: String,
    val memoryMoves: String,
    val sessionCompleteTitle: String,
    val sessionCompleteBody: (score: Int, total: Int) -> String,
    val readAloudHint: String,
    val markPractisedBtn: String,
    val emptyActivityMsg: String,
    val levelTitle: (SyllableDifficultyLevel) -> String,
    val levelDesc: (SyllableDifficultyLevel) -> String,
    val activityMeta: (SyllableActivityKind) -> SyllableActivityMeta
)

private val ArabicSyllableCopy = SyllableUiCopy(
    screenTitle = "تكوين المقاطع",
    screenSubtitle = "اجمع الصوامت والحركات لتكوّن مقاطع تيفيناغ وتقرأها بثقة.",
    heroBadge = "معيار IRCAM • سوس / أكادير",
    heroProgressSuffix = "مقطع",
    labTitle = "مختبر تركيب المقاطع",
    labSubtitle = "اختر صامتاً ثم اضغط على حركة متاحة لترى المقطع وتسمع نطقه.",
    selectConsonantLabel = "1. اختر الصامت",
    selectVowelLabel = "2. اختر الحركة",
    unavailableCombinationNote = "هذا التركيب غير معتاد في تشلحيت أو لا يُدرّس هنا تلقائياً.",
    orthographyLabel = "الرسم الإملائي",
    pronunciationLabel = "النطق التقريبي",
    referenceAudioNotice = "صوت مرجعي إرشادي (ليس تسجيلاً بشرياً أصلياً بعد)",
    nativeVerifiedBadge = "تسجيل ناطق أصلي",
    attestedWordBadge = "موثّق في كلمة",
    draftStatusBadge = "مسوّدة مرجعية",
    practiceThisBtn = "استمع وتدرّب",
    activitiesTitle = "أنشطة التعلّم (A–F)",
    activitiesSubtitle = "ستة تمارين قصيرة ومتنوّعة تجمع الرؤية والسمع والنطق والتركيب.",
    levelsTitle = "مسار التدرّج (6 مستويات)",
    levelsSubtitle = "تدرّج هادئ من الحروف المفردة إلى كلمات تشلحيت الموثّقة.",
    levelLabelPrefix = "المستوى",
    levelLockedHint = "متاح في أي وقت",
    sequencesTitle = "تسلسلات قراءة بسيطة (المستوى 5)",
    sequencesSubtitle = "اقرأ مقاطع متتالية بثبات — دون كلمات مخترعة.",
    drillOnlyTag = "تمرين نطق",
    wordBridgeTitle = "نحو كلمات موثّقة (المستوى 6)",
    wordBridgeSubtitle = "شاهد كيف تتكوّن كلمات تشلحيت المعروفة من مقاطع بسيطة.",
    linguisticNoteTitle = "دقّة لغوية وشفافية",
    linguisticNoteBody = "تيفيناغ IRCAM تستخدم 3 حركات كاملة (ⴰ ⵉ ⵓ). الصوت الحالي إرشاد محلي بانتظار تسجيلات الناطقين الأصليين.",
    schwaNote = "الحركة الخفيفة ⴻ (شوا) إملائية غالباً ولا تُجمع عشوائياً مع كل صامت في تشلحيت.",
    emphaticNote = "الصوامت المفخّمة (ⵟ ⴹ) تفخّم الصوت المجاور وتخفضه سمعياً رغم بقاء الرسم ⴰ ⵉ ⵓ.",
    labiovelarNote = "الصوتان المشفّفان ⴽⵯ و ⴳⵯ لا يُجمعان تلقائياً مع ⵓ لتجنّب التدوير المكرر.",
    startDiscoverBtn = "اكتشف التركيب",
    nextLabel = "التالي",
    finishLabel = "إنهاء",
    retryLabel = "إعادة الجولة",
    revealAidLabel = "إظهار النطق",
    hideAidLabel = "إخفاء النطق",
    listenPrompt = "استمع إلى المقطع ثم اختر كتابته بتيفيناغ",
    watchCarefully = "انتبه جيداً للمقطع…",
    whichSyllableWasShown = "أي مقطع ظهر للتو؟",
    buildTargetPrompt = { latin, ipa -> "ركّب المقطع المقابل لـ «$latin» ($ipa)" },
    checkCombinationBtn = "تحقّق من التركيب",
    clearBtn = "مسح",
    correctMsg = { tif, read -> "أحسنت! $tif يُقرأ «$read»" },
    tryAgainMsg = { expected -> "جرّب مرة أخرى — المقطع الصحيح هو $expected" },
    memoryPairsFound = "الأزواج",
    memoryMoves = "المحاولات",
    sessionCompleteTitle = "عمل رائع!",
    sessionCompleteBody = { score, total -> "أتممت $score من $total بنجاح. يمكنك الإعادة أو التقدّم لمستوى أعلى." },
    readAloudHint = "استمع ثم ردّد بصوت واضح، ويمكنك تسجيل صوتك محلياً للمقارنة.",
    markPractisedBtn = "تدرّبت على نطقه",
    emptyActivityMsg = "لا توجد مقاطع متاحة لهذا النشاط بعد.",
    levelTitle = { lvl ->
        when (lvl) {
            SyllableDifficultyLevel.LEVEL_1_LETTERS -> "الصوامت والحركات"
            SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE -> "تركيب صامت مع حركات"
            SyllableDifficultyLevel.LEVEL_3_RECOGNIZE -> "تعرّف دون مساعدة"
            SyllableDifficultyLevel.LEVEL_4_LISTEN -> "استماع وتمييز"
            SyllableDifficultyLevel.LEVEL_5_SEQUENCES -> "تسلسلات مقطعية"
            SyllableDifficultyLevel.LEVEL_6_WORDS -> "كلمات تشلحيت موثّقة"
        }
    },
    levelDesc = { lvl ->
        when (lvl) {
            SyllableDifficultyLevel.LEVEL_1_LETTERS -> "ميّز الحركات الثلاث الأساسية والصوامت الأولى."
            SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE -> "ابدأ بصامت واحد مثل ⴱ ← ⴱⴰ و ⴱⵉ و ⴱⵓ."
            SyllableDifficultyLevel.LEVEL_3_RECOGNIZE -> "اقرأ المقاطع بتيفيناغ مع إخفاء المساعدة اللاتينية."
            SyllableDifficultyLevel.LEVEL_4_LISTEN -> "اسمع المقطع واختر كتابته الصحيحة."
            SyllableDifficultyLevel.LEVEL_5_SEQUENCES -> "اقرأ سلاسل قصيرة من مقاطع بسيطة."
            SyllableDifficultyLevel.LEVEL_6_WORDS -> "اربط المقاطع بكلمات سوس الموثّقة."
        }
    },
    activityMeta = { kind ->
        when (kind) {
            SyllableActivityKind.DISCOVER -> SyllableActivityMeta("اكتشف", "شاهد الحرفين يندمجان بصرياً مع الصوت.", "اضغط تشغيل لملاحظة اندماج الصامت والحركة.")
            SyllableActivityKind.LISTEN_IDENTIFY -> SyllableActivityMeta("استمع وحدّد", "اسمع المقطع واختر رمزه بتيفيناغ.", "استمع جيداً ثم اختر المقطع المطابق.")
            SyllableActivityKind.READ_ALOUD -> SyllableActivityMeta("اقرأ بصوت عالٍ", "استمع وردّد وسجّل نطقك محلياً للمقارنة.", "اقرأ المقطع بصوت مسموع ثم سجّل إذا رغبت.")
            SyllableActivityKind.BUILD_SYLLABLE -> SyllableActivityMeta("كوّن مقطعاً", "اختر بطاقة الصامت والحركة لتركيب المقطع.", "كوّن المقطع الصحيح من البطاقات بالأسفل.")
            SyllableActivityKind.MEMORY_CHALLENGE -> SyllableActivityMeta("تحدّي الذاكرة", "طابق مقاطع تيفيناغ بقراءتها اللاتينية.", "اقلب البطاقات لطابقة كل مقطع بنطقه.")
            SyllableActivityKind.QUICK_CHALLENGE -> SyllableActivityMeta("تحدّي سريع", "يظهر المقطع لحظياً ثم يُخفى لتتعرّف عليه.", "ركّز عند ظهور المقطع ثم اختره بعد اختفائه.")
        }
    }
)

private val FrenchSyllableCopy = SyllableUiCopy(
    screenTitle = "Formation des syllabes",
    screenSubtitle = "Combinez consonnes et voyelles pour lire et prononcer des syllabes tifinagh.",
    heroBadge = "Norme IRCAM • Souss / Agadir",
    heroProgressSuffix = "syllabes",
    labTitle = "Atelier de syllabes",
    labSubtitle = "Choisissez une consonne puis une voyelle disponible pour former la syllabe.",
    selectConsonantLabel = "1. Choisir une consonne",
    selectVowelLabel = "2. Choisir une voyelle",
    unavailableCombinationNote = "Cette combinaison n'est pas générée automatiquement pour cette consonne.",
    orthographyLabel = "Orthographe",
    pronunciationLabel = "Prononciation",
    referenceAudioNotice = "Repère audio local (en attente de voix natives vérifiées)",
    nativeVerifiedBadge = "Audio natif vérifié",
    attestedWordBadge = "Attestée dans un mot",
    draftStatusBadge = "Brouillon de référence",
    practiceThisBtn = "Écouter et répéter",
    activitiesTitle = "Activités d'apprentissage (A–F)",
    activitiesSubtitle = "Six exercices courts et variés : découvrir, écouter, lire et assembler.",
    levelsTitle = "Progression (6 niveaux)",
    levelsSubtitle = "Un parcours graduel des lettres isolées jusqu'aux mots vérifiés.",
    levelLabelPrefix = "Niveau",
    levelLockedHint = "Accessible librement",
    sequencesTitle = "Séquences de lecture (Niveau 5)",
    sequencesSubtitle = "Lisez des enchaînements simples — sans vocabulaire inventé.",
    drillOnlyTag = "Exercice vocal",
    wordBridgeTitle = "Vers les mots vérifiés (Niveau 6)",
    wordBridgeSubtitle = "Observez comment les mots tachelhit connus se découpent en syllabes.",
    linguisticNoteTitle = "Rigueur linguistique",
    linguisticNoteBody = "L'alphabet IRCAM compte 3 voyelles pleines (ⴰ ⵉ ⵓ). L'audio actuel est un repère local en attente d'enregistrements natifs.",
    schwaNote = "Le schwa ⴻ est surtout orthographique et ne se combine pas librement avec chaque consonne.",
    emphaticNote = "Les emphatiques (ⵟ ⴹ) teintent phonétiquement la voyelle voisine même si la graphie reste ⴰ ⵉ ⵓ.",
    labiovelarNote = "Les labiovélaires ⴽⵯ et ⴳⵯ ne se combinent pas automatiquement avec ⵓ.",
    startDiscoverBtn = "Découvrir",
    nextLabel = "Suivant",
    finishLabel = "Terminer",
    retryLabel = "Recommencer",
    revealAidLabel = "Afficher l'aide",
    hideAidLabel = "Masquer l'aide",
    listenPrompt = "Écoutez la syllabe puis choisissez la bonne forme tifinagh",
    watchCarefully = "Observez bien la syllabe…",
    whichSyllableWasShown = "Quelle syllabe venez-vous de voir ?",
    buildTargetPrompt = { latin, ipa -> "Assemblez la syllabe « $latin » ($ipa)" },
    checkCombinationBtn = "Vérifier la syllabe",
    clearBtn = "Effacer",
    correctMsg = { tif, read -> "Bravo ! $tif se lit « $read »" },
    tryAgainMsg = { expected -> "Essayez encore — la bonne syllabe est $expected" },
    memoryPairsFound = "Paires",
    memoryMoves = "Coups",
    sessionCompleteTitle = "Beau travail !",
    sessionCompleteBody = { score, total -> "Vous avez réussi $score sur $total. Vous pouvez rejouer ou passer au niveau suivant." },
    readAloudHint = "Écoutez, répétez à voix haute et enregistrez-vous localement si souhaité.",
    markPractisedBtn = "Prononciation pratiquée",
    emptyActivityMsg = "Aucune syllabe disponible pour cette activité.",
    levelTitle = { lvl ->
        when (lvl) {
            SyllableDifficultyLevel.LEVEL_1_LETTERS -> "Consonnes et voyelles"
            SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE -> "Combiner avec voyelles"
            SyllableDifficultyLevel.LEVEL_3_RECOGNIZE -> "Lire sans aide"
            SyllableDifficultyLevel.LEVEL_4_LISTEN -> "Écouter et identifier"
            SyllableDifficultyLevel.LEVEL_5_SEQUENCES -> "Séquences de syllabes"
            SyllableDifficultyLevel.LEVEL_6_WORDS -> "Mots tachelhit vérifiés"
        }
    },
    levelDesc = { lvl ->
        when (lvl) {
            SyllableDifficultyLevel.LEVEL_1_LETTERS -> "Repérez les 3 voyelles pleines et les consonnes de départ."
            SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE -> "Combinez une consonne comme ⴱ → ⴱⴰ, ⴱⵉ, ⴱⵓ."
            SyllableDifficultyLevel.LEVEL_3_RECOGNIZE -> "Reconnaissez les syllabes sans translittération."
            SyllableDifficultyLevel.LEVEL_4_LISTEN -> "Identifiez la syllabe à l'oreille."
            SyllableDifficultyLevel.LEVEL_5_SEQUENCES -> "Lisez des suites courtes de syllabes simples."
            SyllableDifficultyLevel.LEVEL_6_WORDS -> "Reliez les syllabes aux mots du Souss attestés."
        }
    },
    activityMeta = { kind ->
        when (kind) {
            SyllableActivityKind.DISCOVER -> SyllableActivityMeta("Découvrir", "Voyez les lettres s'unir avec animation et son.", "Observez l'union de la consonne et de la voyelle.")
            SyllableActivityKind.LISTEN_IDENTIFY -> SyllableActivityMeta("Écouter et identifier", "Écoutez une syllabe puis trouvez sa graphie.", "Écoutez attentivement et choisissez la bonne forme.")
            SyllableActivityKind.READ_ALOUD -> SyllableActivityMeta("Lire à voix haute", "Écoutez, répétez et comparez avec votre voix.", "Lisez la syllabe à voix haute ou enregistrez-vous.")
            SyllableActivityKind.BUILD_SYLLABLE -> SyllableActivityMeta("Construire une syllabe", "Assemblez une carte consonne et une carte voyelle.", "Touchez une consonne puis une voyelle pour former la cible.")
            SyllableActivityKind.MEMORY_CHALLENGE -> SyllableActivityMeta("Défi mémoire", "Associez syllabes tifinagh et lectures latines.", "Retournez les cartes pour former les paires.")
            SyllableActivityKind.QUICK_CHALLENGE -> SyllableActivityMeta("Défi rapide", "La syllabe s'affiche brièvement puis disparaît.", "Mémorisez-la avant qu'elle ne se cache !")
        }
    }
)

private val EnglishSyllableCopy = SyllableUiCopy(
    screenTitle = "Syllable Formation",
    screenSubtitle = "Combine consonants and vowels to read, listen to, and form Tifinagh syllables.",
    heroBadge = "IRCAM Standard • Souss / Agadir",
    heroProgressSuffix = "syllables",
    labTitle = "Interactive Syllable Lab",
    labSubtitle = "Select a consonant and an available vowel to see how they join and hear the cue.",
    selectConsonantLabel = "1. Select consonant",
    selectVowelLabel = "2. Select vowel",
    unavailableCombinationNote = "This combination is not auto-generated for this consonant in Tachelhit.",
    orthographyLabel = "Orthography",
    pronunciationLabel = "Pronunciation",
    referenceAudioNotice = "On-device reference cue (awaiting verified native-speaker pack)",
    nativeVerifiedBadge = "Verified native audio",
    attestedWordBadge = "Attested in word",
    draftStatusBadge = "Reference draft",
    practiceThisBtn = "Listen & practise",
    activitiesTitle = "Learning activities (A–F)",
    activitiesSubtitle = "Six short, varied exercises covering sight, listening, speaking, and building.",
    levelsTitle = "Progressive levels (1–6)",
    levelsSubtitle = "A calm path from single letters to verified Tachelhit words.",
    levelLabelPrefix = "Level",
    levelLockedHint = "Open anytime",
    sequencesTitle = "Simple syllable sequences (Level 5)",
    sequencesSubtitle = "Read short chains smoothly — zero invented words.",
    drillOnlyTag = "Sound drill",
    wordBridgeTitle = "Bridge to verified words (Level 6)",
    wordBridgeSubtitle = "See how attested Souss Tachelhit words split into readable syllables.",
    linguisticNoteTitle = "Linguistic transparency",
    linguisticNoteBody = "IRCAM Neo-Tifinagh uses 3 full vowels (ⴰ ⵉ ⵓ). Audio plays gentle reference cues until native-speaker recordings are added.",
    schwaNote = "Neutral schwa ⴻ is orthographic/epenthetic and is not freely combined with every consonant.",
    emphaticNote = "Emphatic consonants (ⵟ ⴹ) lower and darken neighboring vowels even though spelling keeps ⴰ ⵉ ⵓ.",
    labiovelarNote = "Labiovelar ⴽⵯ and ⴳⵯ omit redundant rounded *kʷu / *gʷu combinations.",
    startDiscoverBtn = "Discover",
    nextLabel = "Next",
    finishLabel = "Finish",
    retryLabel = "Try another round",
    revealAidLabel = "Show aid",
    hideAidLabel = "Hide aid",
    listenPrompt = "Listen to the syllable and pick the matching Tifinagh form",
    watchCarefully = "Watch closely…",
    whichSyllableWasShown = "Which syllable was just shown?",
    buildTargetPrompt = { latin, ipa -> "Build the syllable for “$latin” ($ipa)" },
    checkCombinationBtn = "Check combination",
    clearBtn = "Clear",
    correctMsg = { tif, read -> "Well done! $tif reads “$read”" },
    tryAgainMsg = { expected -> "Try again — the target syllable is $expected" },
    memoryPairsFound = "Pairs",
    memoryMoves = "Moves",
    sessionCompleteTitle = "Great work!",
    sessionCompleteBody = { score, total -> "You completed $score of $total. Retry or step up a level anytime." },
    readAloudHint = "Listen, repeat aloud, and optionally record privately on your device to compare.",
    markPractisedBtn = "Mark practised",
    emptyActivityMsg = "No syllables available for this activity yet.",
    levelTitle = { lvl ->
        when (lvl) {
            SyllableDifficultyLevel.LEVEL_1_LETTERS -> "Consonants & vowels"
            SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE -> "Combine with vowels"
            SyllableDifficultyLevel.LEVEL_3_RECOGNIZE -> "Unassisted reading"
            SyllableDifficultyLevel.LEVEL_4_LISTEN -> "Listen & identify"
            SyllableDifficultyLevel.LEVEL_5_SEQUENCES -> "Syllable sequences"
            SyllableDifficultyLevel.LEVEL_6_WORDS -> "Verified words"
        }
    },
    levelDesc = { lvl ->
        when (lvl) {
            SyllableDifficultyLevel.LEVEL_1_LETTERS -> "Recognize the 3 full vowels and starter consonants."
            SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE -> "Combine one consonant such as ⴱ → ⴱⴰ, ⴱⵉ, ⴱⵓ."
            SyllableDifficultyLevel.LEVEL_3_RECOGNIZE -> "Spot syllables without transliteration aids."
            SyllableDifficultyLevel.LEVEL_4_LISTEN -> "Identify spoken syllables by ear."
            SyllableDifficultyLevel.LEVEL_5_SEQUENCES -> "Read simple sequences of syllables."
            SyllableDifficultyLevel.LEVEL_6_WORDS -> "Connect syllables to attested Souss words."
        }
    },
    activityMeta = { kind ->
        when (kind) {
            SyllableActivityKind.DISCOVER -> SyllableActivityMeta("Discover", "Watch letters animate together with audio.", "Play the cue and watch the consonant join the vowel.")
            SyllableActivityKind.LISTEN_IDENTIFY -> SyllableActivityMeta("Listen & identify", "Hear a syllable and pick its Tifinagh combo.", "Listen carefully and select the matching form.")
            SyllableActivityKind.READ_ALOUD -> SyllableActivityMeta("Read aloud", "Listen, repeat, and optionally record to compare.", "Say the syllable aloud or record locally to compare.")
            SyllableActivityKind.BUILD_SYLLABLE -> SyllableActivityMeta("Build a syllable", "Combine consonant and vowel cards with feedback.", "Tap a consonant and a vowel card to match the prompt.")
            SyllableActivityKind.MEMORY_CHALLENGE -> SyllableActivityMeta("Memory challenge", "Match Tifinagh syllables with Latin readings.", "Flip cards to pair each syllable with its reading.")
            SyllableActivityKind.QUICK_CHALLENGE -> SyllableActivityMeta("Quick challenge", "See a syllable briefly, then pick it from memory.", "Watch carefully before the syllable hides!")
        }
    }
)

fun syllableCopyFor(language: AppLanguage): SyllableUiCopy = when (language) {
    AppLanguage.ARABIC -> ArabicSyllableCopy
    AppLanguage.FRENCH -> FrenchSyllableCopy
    AppLanguage.ENGLISH -> EnglishSyllableCopy
}
