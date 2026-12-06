package com.paulfvt.vocabtoeic.session.domain

import com.paulfvt.vocabtoeic.core.domain.normalizeForComparison
import com.paulfvt.vocabtoeic.grammar.domain.GrammarQuestion

// Vocabulaire tel que le voit la logique de séance, sans rien de Room ni d'Android.

data class VocabWord(
    val id: String,
    val themeId: String,
    val english: String,
    val partOfSpeech: String,
    val translations: List<String>,
    val level: Int,
    // Phrase avec le trou entre accolades ; null pour un mot personnel ajouté sans phrase.
    val exampleEnglish: String?,
    val exampleFrench: String?,
    val family: List<FamilyMember> = emptyList(),
    val preposition: Preposition? = null
)

// Mots embarqués et mots personnels réunis. Un mot personnel dont l'anglais existe aussi dans le vocabulaire
// embarqué (arrivé avec une mise à jour) l'emporte : il garde sa progression et le mot embarqué est ignoré.
fun mergeVocabulary(builtIn: List<VocabWord>, custom: List<VocabWord>): List<VocabWord> {
    val customKeys = custom.map { normalizeForComparison(it.english) }.toSet()
    return builtIn.filter { normalizeForComparison(it.english) !in customKeys } + custom
}

val VocabWord.isCustom: Boolean get() = id.startsWith(CUSTOM_ID_PREFIX)

const val CUSTOM_ID_PREFIX = "custom-"

// Identifiant de répétition espacée d'un mot, et non d'un piège ou d'une question de grammaire.
fun isWordId(reviewId: String): Boolean =
    !reviewId.startsWith(Trap.TRAP_PREFIX) && !reviewId.startsWith(GrammarQuestion.GRAMMAR_PREFIX)

data class FamilyMember(val english: String, val partOfSpeech: String)

data class Preposition(val answer: String, val sentence: String)

enum class TrapKind { CONFUSABLE, FALSE_FRIEND }

data class Trap(val id: String, val kind: TrapKind, val explanation: String, val items: List<TrapItem>) {
    // Les pièges ont leur propre répétition espacée, rangée avec celle des mots sous cet identifiant.
    val reviewId: String get() = TRAP_PREFIX + id

    companion object {
        const val TRAP_PREFIX = "trap:"
    }
}

data class TrapItem(val english: String, val french: String, val sentence: String)

// Phrase coupée autour de son trou : « The meeting has been {scheduled} for Monday. »
data class GapSentence(val before: String, val answer: String, val after: String) {
    companion object {
        private val GAP = Regex("\\{([^{}]+)\\}")

        fun parse(sentence: String): GapSentence? {
            val match = GAP.find(sentence) ?: return null
            return GapSentence(
                before = sentence.substring(0, match.range.first),
                answer = match.groupValues[1],
                after = sentence.substring(match.range.last + 1)
            )
        }
    }

    // Phrase complète sans accolades, pour la correction.
    val full: String get() = before + answer + after
}
