package com.paulfvt.vocabtoeic.grammar.data

import com.paulfvt.vocabtoeic.grammar.domain.GrammarQuestion
import com.paulfvt.vocabtoeic.grammar.domain.GrammarRule
import com.paulfvt.vocabtoeic.grammar.domain.GrammarTopic
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Structure de assets/grammar/grammar.json, produit et validé par tools/grammar/validate.py.

@Serializable
data class GrammarFile(val topics: List<TopicFile>)

@Serializable
data class TopicFile(val topic: TopicDto, val rules: List<RuleDto>, val questions: List<QuestionDto>)

@Serializable
data class TopicDto(val id: String, val name: String, val summary: String)

@Serializable
data class RuleDto(val title: String, val text: String, val example: String)

@Serializable
data class QuestionDto(
    val id: String,
    val level: Int,
    val sentence: String,
    val choices: List<String>,
    val rule: String,
    val fr: String
)

private val json = Json { ignoreUnknownKeys = true }

fun parseGrammarFile(text: String): List<GrammarTopic> = json.decodeFromString<GrammarFile>(text).topics.map { file ->
    GrammarTopic(
        id = file.topic.id,
        name = file.topic.name,
        summary = file.topic.summary,
        rules = file.rules.map { GrammarRule(it.title, it.text, it.example) },
        questions = file.questions.map {
            GrammarQuestion(it.id, file.topic.id, it.level, it.sentence, it.choices, it.rule, it.fr)
        }
    )
}
