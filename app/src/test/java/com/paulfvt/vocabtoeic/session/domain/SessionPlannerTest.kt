package com.paulfvt.vocabtoeic.session.domain

import com.paulfvt.vocabtoeic.grammar.domain.GrammarQuestion
import com.paulfvt.vocabtoeic.grammar.domain.GrammarTopic
import com.paulfvt.vocabtoeic.review.domain.ReviewState
import com.paulfvt.vocabtoeic.session.domain.TestVocab.word
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionPlannerTest {
    private val today = 1_000L
    private val words = (1..30).map {
        word(
            "w$it",
            theme = if (it <=
                15
            ) {
                "hr"
            } else {
                "finance"
            },
            level = if (it % 3 == 0) 2 else 1
        )
    }
    private val planner = SessionPlanner(words, listOf(TestVocab.affectEffect))

    private fun state(due: Long, repetitions: Int = 3, lapses: Int = 0) =
        ReviewState(repetitions, intervalDays = 10, easeFactor = 2.5, dueEpochDay = due, lapses = lapses)

    private fun Exercise.ids() = reviewIds.toSet()
    private fun List<Exercise>.allIds() = flatMap { it.reviewIds }.toSet()

    @Test
    fun `first day gives the new words of level 1 first, introduced then revised in pairs`() {
        val session = planner.dailySession(emptyMap(), emptySet(), today, PlanSettings(newWordsPerDay = 10), Random(1))

        val newIds = session.filterIsInstance<Exercise.Flashcard>().map { it.word.id }
        assertEquals(10, newIds.size)
        assertTrue(newIds.all { id -> words.first { it.id == id }.level == 1 })
        // Chaque groupe de 5 flashcards est suivi de ses paires.
        assertEquals(2, session.count { it is Exercise.Pairs })
        val firstFlashcard = session.indexOfFirst { it is Exercise.Flashcard }
        val firstPairs = session.indexOfFirst { it is Exercise.Pairs }
        assertEquals(firstFlashcard + 5, firstPairs)
        assertEquals(session.subList(firstFlashcard, firstPairs).allIds(), session[firstPairs].ids())
        // Un piège nouveau par jour.
        assertEquals(1, session.count { it is Exercise.TrapChoice })
    }

    @Test
    fun `new words already introduced today are not offered again`() {
        val seenToday = (1..10).map { "w$it" }
        val states = seenToday.associateWith { state(due = today + 1, repetitions = 1) }
        val session = planner.dailySession(
            states,
            seenToday.toSet(),
            today,
            PlanSettings(newWordsPerDay = 10),
            Random(1)
        )
        assertTrue(session.none { it is Exercise.Flashcard && it.englishFirst })
        assertEquals(0, session.size - session.count { it is Exercise.TrapChoice })
    }

    @Test
    fun `due reviews come first, oldest first, capped by the setting`() {
        val states = mapOf(
            "w1" to state(due = today - 5),
            "w2" to state(due = today),
            "w3" to state(due = today - 1),
            "w4" to state(due = today + 1)
        )
        val session = planner.dailySession(
            states,
            emptySet(),
            today,
            PlanSettings(newWordsPerDay = 0, maxReviews = 2),
            Random(1)
        )
        assertEquals(setOf("w1", "w3"), session.allIds())
    }

    @Test
    fun `after a long absence the reviews are capped`() {
        val states = words.associate { it.id to state(due = today - 10) }
        val session = planner.dailySession(states, emptySet(), today, PlanSettings(maxReviews = 12), Random(1))
        assertEquals(12, session.allIds().filterNot { it.startsWith("trap:") }.size)
    }

    @Test
    fun `theme and level settings only filter new words`() {
        val states = mapOf("w20" to state(due = today))
        val session = planner.dailySession(
            states,
            emptySet(),
            today,
            PlanSettings(newWordsPerDay = 30, themeIds = setOf("hr"), maxLevel = 1),
            Random(1)
        )
        val newIds = session.filterIsInstance<Exercise.Flashcard>().filter { it.englishFirst }.map { it.word.id }
        assertTrue(newIds.all { id -> words.first { it.id == id }.let { it.themeId == "hr" && it.level == 1 } })
        assertTrue("w20" in session.allIds())
    }

    @Test
    fun `zero new words per day gives no new word and no new trap`() {
        val session = planner.dailySession(emptyMap(), emptySet(), today, PlanSettings(newWordsPerDay = 0), Random(1))
        assertTrue(session.isEmpty())
    }

    @Test
    fun `a session done for today is empty when reopened`() {
        val states = words.take(10).associate { it.id to state(due = today + 3) } +
            ("trap:affect-effect" to state(due = today + 1))
        val firstSeen = words.take(10).map { it.id }.toSet() + "trap:affect-effect"
        assertTrue(
            planner.dailySession(states, firstSeen, today, PlanSettings(newWordsPerDay = 10), Random(1)).isEmpty()
        )
    }

    @Test
    fun `pairs never mix two words with the same translation`() {
        val applicant = word("applicant", translation = "candidat")
        val candidate = word("candidate", translation = "Candidat")
        val others = (1..4).map { word("o$it") }
        val (pairs, leftovers) = SessionPlanner(emptyList(), emptyList()).groupPairs(
            listOf(applicant, candidate) + others
        )
        pairs.forEach { group ->
            assertTrue(!(applicant in group.words && candidate in group.words))
        }
        assertEquals(6, pairs.sumOf { it.words.size } + leftovers.size)
    }

    @Test
    fun `pairs never mix two words sharing any translation`() {
        val agreement = word("agreement").copy(translations = listOf("accord", "contrat"))
        val contract = word("contract", translation = "contrat")
        val others = (1..3).map { word("o$it") }
        val (pairs, _) = SessionPlanner(emptyList(), emptyList()).groupPairs(listOf(agreement, contract) + others)
        pairs.forEach { group -> assertTrue(!(agreement in group.words && contract in group.words)) }
    }

    @Test
    fun `traps come after the new words`() {
        val session = planner.dailySession(emptyMap(), emptySet(), today, PlanSettings(newWordsPerDay = 5), Random(1))
        assertTrue(session.last() is Exercise.TrapChoice)
    }

    @Test
    fun `groups smaller than three are returned as leftovers`() {
        val (pairs, leftovers) = SessionPlanner(emptyList(), emptyList()).groupPairs(listOf(word("a"), word("b")))
        assertTrue(pairs.isEmpty())
        assertEquals(2, leftovers.size)
    }

    @Test
    fun `practice favours the weakest words of the theme`() {
        val states = mapOf(
            "w1" to state(due = today + 30).copy(intervalDays = 30),
            "w2" to state(due = today + 2).copy(intervalDays = 2)
        )
        val session = planner.practice("hr", states, size = 1, random = Random(1))
        assertTrue("w2" in session.allIds())
        assertTrue("w1" !in session.allIds())
    }

    @Test
    fun `custom words replace built-in words with the same english`() {
        val builtIn = listOf(word("deadline"), word("invoice"))
        val custom = listOf(word("custom-1").copy(english = "Deadline"))
        val merged = mergeVocabulary(builtIn, custom)
        assertEquals(listOf("invoice", "custom-1"), merged.map { it.id })
        assertTrue(merged.last().isCustom)
    }

    @Test
    fun `grammar questions close the daily session without taking the place of new words`() {
        val questions = (1..5).map {
            GrammarQuestion("g$it", "relatives", 1, "The man {who} called.", listOf("who", "whom", "which"), "r", "f")
        }
        val withGrammar = SessionPlanner(
            words,
            listOf(TestVocab.affectEffect),
            listOf(GrammarTopic("relatives", "Pronoms relatifs", "", emptyList(), questions))
        )
        // Une question de grammaire déjà découverte aujourd'hui ne compte pas parmi les nouveaux mots du jour.
        val seenToday = setOf(GrammarQuestion.GRAMMAR_PREFIX + "g1")
        val states = seenToday.associateWith { state(due = today + 1) }

        val session = withGrammar.dailySession(states, seenToday, today, PlanSettings(newWordsPerDay = 10), Random(1))

        assertEquals(10, session.count { it is Exercise.Flashcard })
        val grammar = session.takeLastWhile { it is Exercise.Grammar }
        assertEquals(2, grammar.size)
        assertEquals(2, session.count { it is Exercise.Grammar })
    }

    @Test
    fun `estimated duration rounds up to whole minutes`() {
        assertEquals(0, SessionPlanner.estimatedMinutes(emptyList()))
        assertEquals(1, SessionPlanner.estimatedMinutes(listOf(Exercise.Writing(words.first()))))
        assertEquals(3, SessionPlanner.estimatedMinutes(List(10) { Exercise.Writing(words.first()) }))
    }
}
