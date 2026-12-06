package com.paulfvt.vocabtoeic.library.domain

import com.paulfvt.vocabtoeic.core.domain.findDuplicate
import com.paulfvt.vocabtoeic.session.domain.VocabWord

// Saisie du formulaire « Ajouter un mot », telle que tapée.
data class CustomWordDraft(
    val english: String = "",
    val partOfSpeech: String = "noun",
    // Traductions séparées par des virgules.
    val translations: String = "",
    val themeId: String = "",
    val example: String = "",
    val exampleFrench: String = ""
)

sealed interface DraftCheck {
    data class Valid(
        val english: String,
        val translations: List<String>,
        // Phrase avec le mot entre accolades, prête pour la phrase à trou ; null sans phrase.
        val exampleWithGap: String?,
        val exampleFrench: String?
    ) : DraftCheck

    data object MissingEnglish : DraftCheck

    data object MissingTranslation : DraftCheck

    data object MissingTheme : DraftCheck

    // Le mot existe déjà, embarqué ou ajouté : on le montre plutôt que de créer un doublon.
    data class Duplicate(val existing: VocabWord) : DraftCheck

    // La phrase d'exemple ne contient pas le mot : impossible d'en faire une phrase à trou.
    data object ExampleWithoutWord : DraftCheck
}

// editingId : le mot en cours de modification, qui ne doit pas se trouver lui-même en doublon.
fun checkDraft(draft: CustomWordDraft, existing: List<VocabWord>, editingId: String? = null): DraftCheck {
    val english = draft.english.trim().replace(Regex("\\s+"), " ")
    if (english.isEmpty()) return DraftCheck.MissingEnglish
    val translations = draft.translations.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    if (translations.isEmpty()) return DraftCheck.MissingTranslation
    if (draft.themeId.isBlank()) return DraftCheck.MissingTheme
    findDuplicate(english, existing.filter { it.id != editingId }) { it.english }?.let {
        return DraftCheck.Duplicate(it)
    }
    val example = draft.example.replace("{", "").replace("}", "").trim()
    val exampleWithGap = if (example.isEmpty()) {
        null
    } else {
        markWord(example, english) ?: return DraftCheck.ExampleWithoutWord
    }
    return DraftCheck.Valid(
        english = english,
        translations = translations,
        exampleWithGap = exampleWithGap,
        exampleFrench = draft.exampleFrench.trim().ifEmpty { null }?.takeIf { exampleWithGap != null }
    )
}

// Met entre accolades la première occurrence du mot dans la phrase, sans tenir compte de la casse. Une forme
// fléchie qui commence par le mot (« schedule » → « scheduled ») compte aussi : le mot entier est alors pris.
internal fun markWord(sentence: String, english: String): String? {
    val match = Regex("(?i)(?<![\\p{L}])" + Regex.escape(english) + "[\\p{L}]*").find(sentence) ?: return null
    return sentence.substring(0, match.range.first) + "{" + match.value + "}" + sentence.substring(match.range.last + 1)
}
