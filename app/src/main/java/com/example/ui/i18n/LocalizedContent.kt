package com.example.ui.i18n

import com.example.domain.model.AppLanguage
import com.example.domain.model.BatchInfo
import com.example.domain.model.Chapter
import com.example.domain.model.ChapterSection
import com.example.domain.model.ExampleWord
import com.example.domain.model.ExerciseKind
import com.example.domain.model.LearningItem
import com.example.domain.model.LetterCategory
import com.example.domain.model.MasteryState
import com.example.domain.model.SkillType

data class LocalizedChapter(
    val title: String,
    val description: String,
    val capabilities: String
)

data class LocalizedSection(
    val title: String,
    val purpose: String,
    val interactionLabel: String
)

data class LocalizedBatch(
    val title: String,
    val subtitle: String
)

data class LocalizedExercise(
    val title: String,
    val funName: String,
    val subtitle: String
)

fun Chapter.localized(lang: AppLanguage): LocalizedChapter = when (lang) {
    AppLanguage.ARABIC -> when (id) {
        "ch1_alphabet" -> LocalizedChapter(
            title = "الأبجدية — تيفيناغ الجديدة",
            description = "إتقان حروف تيفيناغ الـ 33 مع الصوت والكتابة وتكوين المقاطع والمقارنات والقراءة المبكرة.",
            capabilities = "التعرّف، الاستماع، الكتابة، تكوين المقاطع، ألعاب الذاكرة، تركيب الكلمات، التقييم"
        )
        "ch2_vocabulary" -> LocalizedChapter(
            title = "المفردات اليومية",
            description = "كلمات أساسية عن العائلة والبيت والطبيعة والطعام والحياة اليومية.",
            capabilities = "مجموعات مفردات مصوّرة وذاكرة سمعية"
        )
        "ch3_greetings" -> LocalizedChapter(
            title = "التحيات والتعابير",
            description = "عبارات الترحيب والأدب والمواقف الاجتماعية اليومية.",
            capabilities = "حوارات قصيرة واستماع واختيار الرد المناسب"
        )
        "ch4_numbers" -> LocalizedChapter(
            title = "الأرقام والعدّ",
            description = "الأرقام والأسعار والوقت والتواريخ ومواقف السوق.",
            capabilities = "تمارين العدّ والكميات والفهم السمعي"
        )
        "ch5_grammar" -> LocalizedChapter(
            title = "أساسيات القواعد",
            description = "الأسماء وحالة الإلحاق وصيغ الأفعال وتراكيب الجمل الواضحة.",
            capabilities = "بناء الجمل وتصريف الأفعال"
        )
        "ch6_reading" -> LocalizedChapter(
            title = "القراءة الموجّهة",
            description = "جمل قصيرة وملاحظات وقصص يومية مدقّقة.",
            capabilities = "نصوص متدرجة وفهم المقروء"
        )
        "ch7_listening" -> LocalizedChapter(
            title = "الاستماع الطبيعي",
            description = "تسجيلات من كلام سوس وأكادير بسرعة طبيعية.",
            capabilities = "مقاطع صوتية ونصوص مرافقة"
        )
        "ch8_conversation" -> LocalizedChapter(
            title = "التدرّب على المحادثة",
            description = "حوارات موجّهة وتمارين نطق للمواقف اليومية.",
            capabilities = "أدوار حوارية ومقارنة النطق"
        )
        else -> LocalizedChapter(title, description, exampleCapabilities)
    }
    AppLanguage.FRENCH -> when (id) {
        "ch1_alphabet" -> LocalizedChapter(
            title = "Alphabet — Néo-tifinagh",
            description = "Maîtrisez les 33 lettres IRCAM avec son, écriture, syllabes, contrastes et premiers mots.",
            capabilities = "Reconnaissance, écoute, tracé, syllabes, jeux mémoire, mots et évaluation"
        )
        "ch2_vocabulary" -> LocalizedChapter(
            title = "Vocabulaire du quotidien",
            description = "Mots essentiels : famille, maison, nature, cuisine et vie courante.",
            capabilities = "Séries thématiques et audio"
        )
        "ch3_greetings" -> LocalizedChapter(
            title = "Salutations et expressions",
            description = "Formules de politesse, accueils chaleureux et échanges courants.",
            capabilities = "Dialogues courts et choix de réponse"
        )
        "ch4_numbers" -> LocalizedChapter(
            title = "Nombres et comptage",
            description = "Chiffres, prix, heure, dates et situations de marché.",
            capabilities = "Exercices de comptage et compréhension orale"
        )
        "ch5_grammar" -> LocalizedChapter(
            title = "Bases de grammaire",
            description = "Noms, état d'annexion, aspects verbaux et schémas de phrases.",
            capabilities = "Construction de phrases et conjugaison"
        )
        "ch6_reading" -> LocalizedChapter(
            title = "Lecture guidée",
            description = "Phrases courtes, notes et petits récits validés.",
            capabilities = "Textes progressifs et compréhension"
        )
        "ch7_listening" -> LocalizedChapter(
            title = "Écoute naturelle",
            description = "Enregistrements de parler Souss/Agadir à rythme naturel.",
            capabilities = "Extraits audio et transcriptions"
        )
        "ch8_conversation" -> LocalizedChapter(
            title = "Pratique de la conversation",
            description = "Dialogues guidés et répétition orale du quotidien.",
            capabilities = "Jeux de rôle et auto-enregistrement"
        )
        else -> LocalizedChapter(title, description, exampleCapabilities)
    }
    AppLanguage.ENGLISH -> LocalizedChapter(title, description, exampleCapabilities)
}

fun ChapterSection.localized(lang: AppLanguage): LocalizedSection = when (lang) {
    AppLanguage.ARABIC -> when (id) {
        "sec_1_meet" -> LocalizedSection(
            title = "تعرّف على تيفيناغ",
            purpose = "فهم نظام كتابة IRCAM واتجاه القراءة من اليسار إلى اليمين والمساعدات.",
            interactionLabel = "مقدمة موجّهة"
        )
        "sec_2_explore" -> LocalizedSection(
            title = "استكشف الأبجدية",
            purpose = "تصفّح الحروف الـ 33 حسب المجموعات أو عائلة الصوت في أي وقت.",
            interactionLabel = "اضغط على حرف"
        )
        "sec_3_batches" -> LocalizedSection(
            title = "تعلّم الحروف على مجموعات",
            purpose = "7 مجموعات هادئة وفق خطوات: شاهد ← اسمع ← افهم ← انطق ← تتبّع ← اكتب ← استرجع ← استعمل.",
            interactionLabel = "دروس الحروف"
        )
        "sec_4_hear" -> LocalizedSection(
            title = "اسمع الأصوات",
            purpose = "ربط الصوت بالحرف بشكل واضح مع إمكانية الإعادة.",
            interactionLabel = "مهام صوتية"
        )
        "sec_5_write" -> LocalizedSection(
            title = "اكتب الحروف",
            purpose = "تتبّع مسارات الرسم، ثم انسخ، ثم اكتب من الذاكرة.",
            interactionLabel = "تتبّع وارسم"
        )
        "sec_6_contrast" -> LocalizedSection(
            title = "ميّز الفروق",
            purpose = "التمييز بين الأشكال المتقاربة والأصوات العادية والمفخّمة.",
            interactionLabel = "تمارين مقارنة"
        )
        "sec_7_games" -> LocalizedSection(
            title = "العب للتذكّر",
            purpose = "تعزيز الاسترجاع النشط بألعاب قصيرة وممتعة.",
            interactionLabel = "ألعاب قصيرة"
        )
        "sec_syllables" -> LocalizedSection(
            title = "تكوين المقاطع",
            purpose = "اجمع الصوامت والحركات (مثل ⴱ + ⴰ ← ⴱⴰ)، واستمع واقرأ بصوت عالٍ قبل الكلمات.",
            interactionLabel = "مختبر تفاعلي"
        )
        "sec_8_words" -> LocalizedSection(
            title = "اقرأ أولى الكلمات",
            purpose = "تركيب كلمات تشلحيت يومية بالحروف التي تعلّمتها.",
            interactionLabel = "تركيب الكلمات"
        )
        "sec_9_review" -> LocalizedSection(
            title = "المراجعة المستحقة",
            purpose = "راجع الحروف قبل نسيانها دون أي ضغط أو عدّاد متتالٍ.",
            interactionLabel = "مراجعة ذكية"
        )
        "sec_10_challenge" -> LocalizedSection(
            title = "تحدّي الفصل",
            purpose = "تقييم شامل مع تفصيل واضح حسب كل مهارة.",
            interactionLabel = "التقييم"
        )
        else -> LocalizedSection(title, purpose, interactionLabel)
    }
    AppLanguage.FRENCH -> when (id) {
        "sec_1_meet" -> LocalizedSection(
            title = "Découvrir le tifinagh",
            purpose = "Comprendre le système IRCAM, le sens de lecture et les aides.",
            interactionLabel = "Intro guidée"
        )
        "sec_2_explore" -> LocalizedSection(
            title = "Explorer l'alphabet",
            purpose = "Parcourir les 33 lettres par famille sonore ou par série.",
            interactionLabel = "Touchez"
        )
        "sec_3_batches" -> LocalizedSection(
            title = "Apprendre par séries",
            purpose = "7 petites séries calmes : Voir → Écouter → Comprendre → Dire → Tracer → Écrire → Rappeler → Utiliser.",
            interactionLabel = "Leçons"
        )
        "sec_4_hear" -> LocalizedSection(
            title = "Écouter les sons",
            purpose = "Associer clairement chaque son à sa lettre avec réécoute.",
            interactionLabel = "Audio"
        )
        "sec_5_write" -> LocalizedSection(
            title = "Écrire les lettres",
            purpose = "Suivre le tracé guidé, copier puis écrire de mémoire.",
            interactionLabel = "Tracer"
        )
        "sec_6_contrast" -> LocalizedSection(
            title = "Repérer les différences",
            purpose = "Distinguer les formes proches et les sons simples ou emphatiques.",
            interactionLabel = "Contrastes"
        )
        "sec_7_games" -> LocalizedSection(
            title = "Jouer pour retenir",
            purpose = "Renforcer la mémoire active grâce à des mini-jeux variés.",
            interactionLabel = "Mini-jeux"
        )
        "sec_syllables" -> LocalizedSection(
            title = "Formation des syllabes",
            purpose = "Combinez consonnes et voyelles (ex. ⴱ + ⴰ → ⴱⴰ), écoutez et lisez avant les mots.",
            interactionLabel = "Atelier"
        )
        "sec_8_words" -> LocalizedSection(
            title = "Lire vos premiers mots",
            purpose = "Assembler des mots courants de tachelhit du Souss.",
            interactionLabel = "Mots"
        )
        "sec_9_review" -> LocalizedSection(
            title = "Révisions du jour",
            purpose = "Revoir les lettres avant de les oublier, sans pression.",
            interactionLabel = "Révision"
        )
        "sec_10_challenge" -> LocalizedSection(
            title = "Défi du chapitre",
            purpose = "Évaluation mixte avec bilan détaillé par compétence.",
            interactionLabel = "Bilan"
        )
        else -> LocalizedSection(title, purpose, interactionLabel)
    }
    AppLanguage.ENGLISH -> LocalizedSection(title, purpose, interactionLabel)
}

fun BatchInfo.localized(lang: AppLanguage): LocalizedBatch = when (lang) {
    AppLanguage.ARABIC -> when (id) {
        1 -> LocalizedBatch("الحركات والمرتكزات الأولى", "ثلاث حركات أساسية مع M و N — كافية لقراءة أولى كلماتك.")
        2 -> LocalizedBatch("صوامت يومية", "خمسة حروف شائعة تسمعها في معظم الجمل.")
        3 -> LocalizedBatch("الاحتكاكية وحرف ياز", "تعرّف على S و F و W و Y والحرف الأمازيغي الرمزي ⵣ (ياز).")
        4 -> LocalizedBatch("الوقفية والشوا والأصوات اللينة", "أضف K و G والشوا الخفيفة ⴻ مع SH و ZH.")
        5 -> LocalizedBatch("الأزواج المفخّمة", "نظائر عميقة ومفخّمة لحروف T و D و S و R و Z.")
        6 -> LocalizedBatch("الأصوات الحلقية والخلفية", "ستة أصوات مميّزة تُنطق من مؤخرة الفم والحلق.")
        7 -> LocalizedBatch("المركّبات المشفّفة", "الصوتان المضمومان Kʷ و Gʷ مع علامة التشفّف ⵯ.")
        else -> LocalizedBatch(title, subtitle)
    }
    AppLanguage.FRENCH -> when (id) {
        1 -> LocalizedBatch("Voyelles et repères", "Trois voyelles essentielles plus M et N pour vos premiers mots.")
        2 -> LocalizedBatch("Consonnes courantes", "Cinq consonnes fréquentes entendues dans presque chaque phrase.")
        3 -> LocalizedBatch("Fricatives et Yaz", "Découvrez S, F, W, Y et la lettre emblématique ⵣ (yaz).")
        4 -> LocalizedBatch("Occlusives et schwa", "Ajoutez K, G, le schwa discret ⴻ, ainsi que SH et ZH.")
        5 -> LocalizedBatch("Paires emphatiques", "Les variantes profondes de T, D, S, R et Z en tachelhit.")
        6 -> LocalizedBatch("Sons profonds et gutturaux", "Six sons caractéristiques articulés vers la gorge.")
        7 -> LocalizedBatch("Digrammes labiovélaires", "Kʷ et Gʷ arrondis grâce au modificateur ⵯ.")
        else -> LocalizedBatch(title, subtitle)
    }
    AppLanguage.ENGLISH -> LocalizedBatch(title, subtitle)
}

fun LetterCategory.localizedDisplayName(lang: AppLanguage): String = when (lang) {
    AppLanguage.ARABIC -> when (this) {
        LetterCategory.VOWEL -> "حركات"
        LetterCategory.CONSONANT -> "صوامت أساسية"
        LetterCategory.EMPHATIC -> "أصوات مفخّمة"
        LetterCategory.BACK_SOUND -> "أصوات حلقية وخلفية"
        LetterCategory.LABIOVELAR -> "مشفّفة"
    }
    AppLanguage.FRENCH -> when (this) {
        LetterCategory.VOWEL -> "Voyelles"
        LetterCategory.CONSONANT -> "Consonnes"
        LetterCategory.EMPHATIC -> "Emphatiques"
        LetterCategory.BACK_SOUND -> "Sons profonds"
        LetterCategory.LABIOVELAR -> "Labiovélaires"
    }
    AppLanguage.ENGLISH -> displayName
}

fun LetterCategory.localizedShortLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.ARABIC -> when (this) {
        LetterCategory.VOWEL -> "حركات"
        LetterCategory.CONSONANT -> "صوامت"
        LetterCategory.EMPHATIC -> "مفخّمة"
        LetterCategory.BACK_SOUND -> "حلقية"
        LetterCategory.LABIOVELAR -> "مشفّفة"
    }
    AppLanguage.FRENCH -> when (this) {
        LetterCategory.VOWEL -> "Voyelles"
        LetterCategory.CONSONANT -> "Consonnes"
        LetterCategory.EMPHATIC -> "Emphatiques"
        LetterCategory.BACK_SOUND -> "Gorge"
        LetterCategory.LABIOVELAR -> "Labio."
    }
    AppLanguage.ENGLISH -> shortLabel
}

fun SkillType.localizedName(lang: AppLanguage): String = when (lang) {
    AppLanguage.ARABIC -> when (this) {
        SkillType.VISUAL_RECOGNITION -> "التعرّف البصري"
        SkillType.SOUND_ASSOCIATION -> "الاستماع"
        SkillType.DISCRIMINATION -> "التمييز"
        SkillType.WRITING -> "الكتابة"
        SkillType.ACTIVE_RECALL -> "الاسترجاع"
        SkillType.WORD_READING -> "قراءة الكلمات"
    }
    AppLanguage.FRENCH -> when (this) {
        SkillType.VISUAL_RECOGNITION -> "Reconnaissance"
        SkillType.SOUND_ASSOCIATION -> "Écoute"
        SkillType.DISCRIMINATION -> "Discrimination"
        SkillType.WRITING -> "Écriture"
        SkillType.ACTIVE_RECALL -> "Rappel"
        SkillType.WORD_READING -> "Lecture"
    }
    AppLanguage.ENGLISH -> displayName
}

fun MasteryState.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.ARABIC -> when (this) {
        MasteryState.NEW -> "جديد"
        MasteryState.LEARNING -> "قيد التعلّم"
        MasteryState.PRACTISING -> "يتدرّب"
        MasteryState.FAMILIAR -> "مألوف"
        MasteryState.MASTERED -> "متقن"
        MasteryState.REVIEW_DUE -> "للمراجعة"
    }
    AppLanguage.FRENCH -> when (this) {
        MasteryState.NEW -> "Nouveau"
        MasteryState.LEARNING -> "En cours"
        MasteryState.PRACTISING -> "Entraînement"
        MasteryState.FAMILIAR -> "Familier"
        MasteryState.MASTERED -> "Maîtrisé"
        MasteryState.REVIEW_DUE -> "À revoir"
    }
    AppLanguage.ENGLISH -> label
}

fun ExerciseKind.localized(lang: AppLanguage): LocalizedExercise = when (lang) {
    AppLanguage.ARABIC -> when (this) {
        ExerciseKind.FIND_THE_LETTER -> LocalizedExercise("جد الحرف", "صائد الأشكال", "حدّد حرف تيفيناغ المطلوب بين الخيارات")
        ExerciseKind.HEAR_AND_CHOOSE -> LocalizedExercise("اسمع واختر", "مكتشف الأصوات", "استمع إلى الصوت ثم اختر حرفه")
        ExerciseKind.LETTER_TO_SOUND -> LocalizedExercise("الحرف إلى الصوت", "مطابقة الصوت", "اربط الحرف المعروض بنطقه الصحيح")
        ExerciseKind.MATCH_PAIRS -> LocalizedExercise("طابق الأزواج", "لعبة المطابقة", "اربط حروف تيفيناغ بأسمائها وأصواتها")
        ExerciseKind.ODD_ONE_OUT -> LocalizedExercise("الحرف المختلف", "عين حادّة", "اعثر على الحرف المختلف عن البقية")
        ExerciseKind.MISSING_LETTER -> LocalizedExercise("الحرف الناقص", "إكمال الفراغ", "أكمل الكلمة أو التسلسل القصير")
        ExerciseKind.MEMORY_MATCH -> LocalizedExercise("مطابقة الذاكرة", "إنقاذ الذاكرة", "اقلب البطاقات وطابق الحروف بأصواتها")
        ExerciseKind.LISTEN_DETECTIVE -> LocalizedExercise("المحقّق السمعي", "تمييز الأصوات", "فرّق بين الحروف المتشابهة شكلاً أو صوتاً")
        ExerciseKind.BUILD_A_WORD -> LocalizedExercise("كوّن كلمة", "بنّاء الكلمات", "رتّب الحروف لتكوين كلمة بتشلحيت")
        ExerciseKind.QUICK_FLASH -> LocalizedExercise("ومضة سريعة", "استرجاع سريع", "مؤقّت لطيف اختياري للحروف المألوفة")
        ExerciseKind.WRITE_FROM_MEMORY -> LocalizedExercise("اكتب من الذاكرة", "صفحة بيضاء", "ارسم الحرف ثم قارنه بالمسار")
        ExerciseKind.MIXED_CHALLENGE -> LocalizedExercise("تحدّي متنوّع", "لغز اليوم", "مزيج قصير من التعرّف والصوت والاسترجاع")
    }
    AppLanguage.FRENCH -> when (this) {
        ExerciseKind.FIND_THE_LETTER -> LocalizedExercise("Trouver la lettre", "Chasse aux formes", "Repérez le bon glyphe tifinagh")
        ExerciseKind.HEAR_AND_CHOOSE -> LocalizedExercise("Écouter et choisir", "Détective sonore", "Écoutez l'indice et choisissez la lettre")
        ExerciseKind.LETTER_TO_SOUND -> LocalizedExercise("Lettre vers son", "Accord vocal", "Associez la lettre à son son")
        ExerciseKind.MATCH_PAIRS -> LocalizedExercise("Associer les paires", "Jeu d'association", "Reliez les lettres à leurs sons")
        ExerciseKind.ODD_ONE_OUT -> LocalizedExercise("L'intrus", "Œil vif", "Trouvez la lettre différente des autres")
        ExerciseKind.MISSING_LETTER -> LocalizedExercise("Lettre manquante", "Compléter", "Complétez une courte série ou un mot")
        ExerciseKind.MEMORY_MATCH -> LocalizedExercise("Jeu de mémoire", "Mémoire vive", "Retournez et associez lettres et sons")
        ExerciseKind.LISTEN_DETECTIVE -> LocalizedExercise("Contraste sonore", "Détective audio", "Distinguez les paires proches")
        ExerciseKind.BUILD_A_WORD -> LocalizedExercise("Former un mot", "Bâtisseur de mots", "Assemblez des lettres en mot tachelhit")
        ExerciseKind.QUICK_FLASH -> LocalizedExercise("Flash rapide", "Réflexe", "Chrono doux optionnel")
        ExerciseKind.WRITE_FROM_MEMORY -> LocalizedExercise("Écrire de mémoire", "Page blanche", "Tracez la lettre puis comparez")
        ExerciseKind.MIXED_CHALLENGE -> LocalizedExercise("Défi mixte", "Défi du jour", "Un mélange court de reconnaissance et rappel")
    }
    AppLanguage.ENGLISH -> LocalizedExercise(title, funName, subtitle)
}

fun ExampleWord.localizedMeaning(lang: AppLanguage): String = when (lang) {
    AppLanguage.ARABIC -> when (id) {
        "ex_aman" -> "الماء"
        "ex_immi" -> "أمي"
        "ex_baba" -> "أبي"
        "ex_azul" -> "مرحباً / سلام"
        "ex_tit" -> "العين"
        "ex_awal" -> "الكلمة / الكلام"
        "ex_ul" -> "القلب"
        "ex_afus" -> "اليد"
        "ex_tammnt" -> "العسل"
        "ex_argaz" -> "الرجل"
        "ex_agadir" -> "المخزن / مدينة أكادير"
        "ex_id" -> "الليل"
        "ex_ayyur" -> "القمر / الشهر"
        "ex_souss" -> "جهة سوس"
        else -> meaning
    }
    AppLanguage.FRENCH -> when (id) {
        "ex_aman" -> "eau"
        "ex_immi" -> "ma mère"
        "ex_baba" -> "mon père"
        "ex_azul" -> "bonjour / paix"
        "ex_tit" -> "œil"
        "ex_awal" -> "mot / parole"
        "ex_ul" -> "cœur"
        "ex_afus" -> "main"
        "ex_tammnt" -> "miel"
        "ex_argaz" -> "homme"
        "ex_agadir" -> "grenier / Agadir"
        "ex_id" -> "nuit"
        "ex_ayyur" -> "lune / mois"
        "ex_souss" -> "région du Souss"
        else -> meaning
    }
    AppLanguage.ENGLISH -> meaning
}

fun localizedNextReason(
    lang: AppLanguage,
    seenCount: Int,
    dueCount: Int,
    nextLetter: LearningItem?
): String = when (lang) {
    AppLanguage.ARABIC -> when {
        dueCount > 0 -> "$dueCount حرف جاهز للمراجعة المتباعدة"
        seenCount == 0 -> "ابدأ المجموعة 1: الحركات والمرتكزات"
        nextLetter != null -> "تابع المجموعة ${nextLetter.batchId}: تعلّم ${nextLetter.glyph} (${nextLetter.name})"
        else -> "تعرّفت على جميع الحروف الـ 33 — عزّز إتقانك"
    }
    AppLanguage.FRENCH -> when {
        dueCount > 0 -> "$dueCount lettre(s) prête(s) à revoir"
        seenCount == 0 -> "Débuter la série 1 : voyelles et repères"
        nextLetter != null -> "Continuer la série ${nextLetter.batchId} : ${nextLetter.glyph} (${nextLetter.name})"
        else -> "Les 33 lettres sont vues — perfectionnez votre maîtrise"
    }
    AppLanguage.ENGLISH -> when {
        dueCount > 0 -> "$dueCount letter${if (dueCount == 1) "" else "s"} ready for spaced review"
        seenCount == 0 -> "Start Batch 1: vowels & anchors"
        nextLetter != null -> "Continue Batch ${nextLetter.batchId}: learn ${nextLetter.glyph} (${nextLetter.name})"
        else -> "All 33 letters introduced — refine mastery"
    }
}
