package com.example.ui.i18n

import com.example.domain.model.AppLanguage
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ExercisePrompt

data class LocalizedPromptText(
    val instruction: String,
    val explanation: String
)

fun ExercisePrompt.localizedText(lang: AppLanguage): LocalizedPromptText {
    if (lang == AppLanguage.ENGLISH) {
        return LocalizedPromptText(instruction, explanation)
    }
    val item = targetItem
    val note = item.localizedNote(lang)
    val word = exampleWord

    return when (lang) {
        AppLanguage.ARABIC -> when (kind) {
            ExerciseKind.FIND_THE_LETTER, ExerciseKind.QUICK_FLASH -> LocalizedPromptText(
                instruction = "جد الحرف للصوت «${item.name}» (${item.ipa})",
                explanation = "${item.glyph} هو ${item.name} — ${note.articulationCue}"
            )
            ExerciseKind.HEAR_AND_CHOOSE -> LocalizedPromptText(
                instruction = "اضغط على الاستماع ثم اختر الحرف الذي سمعته.",
                explanation = "هذا الصوت يخص الحرف ${item.glyph} (${item.name}، ${item.ipa})."
            )
            ExerciseKind.LETTER_TO_SOUND -> LocalizedPromptText(
                instruction = "ما الصوت الذي يمثّله هذا الحرف؟",
                explanation = "${item.glyph} يُنطق ${item.ipa} (${item.name}). ${note.tip}"
            )
            ExerciseKind.ODD_ONE_OUT -> LocalizedPromptText(
                instruction = "اعثر على الحرف المختلف عن البقية.",
                explanation = "الحرف ${item.glyph} (${item.name}) يختلف عن البقية — لاحظ شكله وخطوطه."
            )
            ExerciseKind.LISTEN_DETECTIVE -> LocalizedPromptText(
                instruction = "استمع بتركيز — أي حرف من الاثنين يطابق الصوت؟",
                explanation = "${item.glyph} (${item.ipa}): ${note.articulationCue}"
            )
            ExerciseKind.MISSING_LETTER -> if (word != null) {
                LocalizedPromptText(
                    instruction = "أكمل كلمة «${word.localizedMeaning(lang)}» (${word.latinAid})",
                    explanation = "${word.tifinagh} تعني «${word.localizedMeaning(lang)}». الحرف الناقص هو ${item.glyph} (${item.name})."
                )
            } else {
                LocalizedPromptText(
                    instruction = "أي حرف ناقص من هذه المجموعة؟",
                    explanation = "الحرف الناقص هو ${item.glyph} (${item.name}، ${item.ipa})."
                )
            }
            ExerciseKind.MATCH_PAIRS -> LocalizedPromptText(
                instruction = "طابق كل حرف مع صوته",
                explanation = "مطابقة رائعة! الربط بين الشكل والصوت يقوّي التذكّر."
            )
            ExerciseKind.MEMORY_MATCH -> LocalizedPromptText(
                instruction = "اعثر على كل أزواج حروف تيفيناغ وبطاقات الأصوات.",
                explanation = "أحسنت في تقوية الذاكرة!"
            )
            ExerciseKind.BUILD_A_WORD -> if (word != null) {
                LocalizedPromptText(
                    instruction = "كوّن كلمة تشلحيت بمعنى «${word.localizedMeaning(lang)}» (${word.latinAid})",
                    explanation = "${word.tifinagh} (${word.latinAid}) — «${word.localizedMeaning(lang)}»."
                )
            } else LocalizedPromptText(instruction, explanation)
            ExerciseKind.WRITE_FROM_MEMORY -> LocalizedPromptText(
                instruction = "اكتب الحرف ${item.name} (${item.ipa}) من الذاكرة.",
                explanation = "قارن رسمك بالمسار الإرشادي للحرف ${item.glyph} (${item.name})."
            )
            ExerciseKind.MIXED_CHALLENGE -> LocalizedPromptText(instruction, explanation)
        }
        AppLanguage.FRENCH -> when (kind) {
            ExerciseKind.FIND_THE_LETTER, ExerciseKind.QUICK_FLASH -> LocalizedPromptText(
                instruction = "Trouvez la lettre pour « ${item.name} » (${item.ipa})",
                explanation = "${item.glyph} correspond à ${item.name} — ${note.articulationCue}"
            )
            ExerciseKind.HEAR_AND_CHOOSE -> LocalizedPromptText(
                instruction = "Écoutez puis choisissez la lettre entendue.",
                explanation = "Cet indice correspond à ${item.glyph} (${item.name}, ${item.ipa})."
            )
            ExerciseKind.LETTER_TO_SOUND -> LocalizedPromptText(
                instruction = "Quel son correspond à cette lettre ?",
                explanation = "${item.glyph} fait ${item.ipa} (${item.name}). ${note.tip}"
            )
            ExerciseKind.ODD_ONE_OUT -> LocalizedPromptText(
                instruction = "Repérez la lettre différente des autres.",
                explanation = "${item.glyph} (${item.name}) se distingue des autres par sa forme."
            )
            ExerciseKind.LISTEN_DETECTIVE -> LocalizedPromptText(
                instruction = "Écoutez bien — laquelle de ces deux lettres correspond ?",
                explanation = "${item.glyph} (${item.ipa}) : ${note.articulationCue}"
            )
            ExerciseKind.MISSING_LETTER -> if (word != null) {
                LocalizedPromptText(
                    instruction = "Complétez le mot « ${word.localizedMeaning(lang)} » (${word.latinAid})",
                    explanation = "${word.tifinagh} signifie « ${word.localizedMeaning(lang)} ». Lettre manquante : ${item.glyph} (${item.name})."
                )
            } else {
                LocalizedPromptText(
                    instruction = "Quelle lettre manque dans cette série ?",
                    explanation = "La lettre manquante est ${item.glyph} (${item.name}, ${item.ipa})."
                )
            }
            ExerciseKind.MATCH_PAIRS -> LocalizedPromptText(
                instruction = "Associez chaque lettre à son son",
                explanation = "Belle association ! Cela renforce votre mémoire."
            )
            ExerciseKind.MEMORY_MATCH -> LocalizedPromptText(
                instruction = "Retrouvez toutes les paires lettre / son.",
                explanation = "Bravo pour votre mémoire !"
            )
            ExerciseKind.BUILD_A_WORD -> if (word != null) {
                LocalizedPromptText(
                    instruction = "Formez le mot tachelhit pour « ${word.localizedMeaning(lang)} » (${word.latinAid})",
                    explanation = "${word.tifinagh} (${word.latinAid}) — « ${word.localizedMeaning(lang)} »."
                )
            } else LocalizedPromptText(instruction, explanation)
            ExerciseKind.WRITE_FROM_MEMORY -> LocalizedPromptText(
                instruction = "Écrivez la lettre ${item.name} (${item.ipa}) de mémoire.",
                explanation = "Comparez votre tracé au modèle ${item.glyph} (${item.name})."
            )
            ExerciseKind.MIXED_CHALLENGE -> LocalizedPromptText(instruction, explanation)
        }
        AppLanguage.ENGLISH -> LocalizedPromptText(instruction, explanation)
    }
}
