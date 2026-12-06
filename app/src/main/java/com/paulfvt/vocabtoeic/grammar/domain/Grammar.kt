package com.paulfvt.vocabtoeic.grammar.domain

import com.paulfvt.vocabtoeic.session.domain.GapSentence

// Exercices de grammaire façon Part 5 : une phrase à trou et des choix rédigés à la main (who / whom / whose…).

data class GrammarTopic(
    val id: String,
    val name: String,
    val summary: String,
    val rules: List<GrammarRule>,
    val questions: List<GrammarQuestion>
)

data class GrammarRule(val title: String, val text: String, val example: String)

data class GrammarQuestion(
    val id: String,
    val topicId: String,
    val level: Int,
    // Phrase avec la bonne réponse entre accolades.
    val sentence: String,
    val choices: List<String>,
    // Règle en une phrase et traduction, montrées dans la correction.
    val rule: String,
    val french: String
) {
    // Chaque question a sa propre répétition espacée, rangée avec celle des mots sous cet identifiant.
    val reviewId: String get() = GRAMMAR_PREFIX + id

    companion object {
        const val GRAMMAR_PREFIX = "grammar:"
    }
}

val GrammarQuestion.gap: GapSentence get() = requireNotNull(GapSentence.parse(sentence)) { "Question sans trou : $id" }
