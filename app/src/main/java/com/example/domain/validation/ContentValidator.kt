package com.example.domain.validation

import com.example.domain.contract.ContentValidationReport
import com.example.domain.model.ExampleWord
import com.example.domain.model.LearningItem

object ContentValidator {
    fun validate(
        letters: List<LearningItem>,
        examples: List<ExampleWord>
    ): ContentValidationReport {
        val issues = mutableListOf<String>()

        val seenIds = mutableSetOf<String>()
        val letterIds = letters.map { it.id }.toSet()

        letters.forEach { letter ->
            if (!seenIds.add(letter.id)) {
                issues.add("Duplicate letter ID: ${letter.id}")
            }
            if (letter.glyph.isBlank()) {
                issues.add("Empty glyph for ${letter.id}")
            }
            if (letter.ipa.isBlank()) {
                issues.add("Missing IPA for ${letter.id}")
            }
            if (letter.strokes.isEmpty()) {
                issues.add("Missing stroke guide for ${letter.id}")
            }
            letter.contrastIds.forEach { cid ->
                if (cid !in letterIds) {
                    issues.add("Contrast ID '$cid' referenced by '${letter.id}' does not exist")
                }
            }
        }

        val exampleIds = mutableSetOf<String>()
        examples.forEach { word ->
            if (!exampleIds.add(word.id)) {
                issues.add("Duplicate example word ID: ${word.id}")
            }
            word.letterIds.forEach { lid ->
                if (lid !in letterIds) {
                    issues.add("Example word '${word.id}' references missing letter '$lid'")
                }
            }
        }

        return ContentValidationReport(
            isValid = issues.isEmpty(),
            letterCount = letters.size,
            exampleWordCount = examples.size,
            issues = issues
        )
    }
}
