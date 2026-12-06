package com.paulfvt.vocabtoeic.grammar.data

import com.paulfvt.vocabtoeic.grammar.domain.gap
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Vérifie le fichier de grammaire embarqué tel que l'app le lit : chaque question a un trou, des choix différents
// et la bonne réponse une seule fois parmi eux.
class ShippedGrammarTest {
    private val topics = parseGrammarFile(File("src/main/assets/grammar/grammar.json").readText())

    @Test
    fun `every topic has rules and questions`() {
        assertEquals(5, topics.size)
        topics.forEach { topic ->
            assertTrue(topic.id, topic.rules.isNotEmpty())
            assertTrue(topic.id, topic.questions.size >= 20)
        }
    }

    @Test
    fun `every question has a single right answer among distinct choices`() {
        val questions = topics.flatMap { it.questions }
        questions.forEach { question ->
            val answer = question.gap.answer
            assertEquals(question.id, 1, question.choices.count { it == answer })
            assertEquals(question.id, question.choices.size, question.choices.map { it.lowercase() }.toSet().size)
        }
        assertEquals(questions.size, questions.map { it.id }.toSet().size)
    }
}
