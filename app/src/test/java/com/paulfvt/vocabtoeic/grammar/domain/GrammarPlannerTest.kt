package com.paulfvt.vocabtoeic.grammar.domain

import com.paulfvt.vocabtoeic.review.domain.ReviewState
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GrammarPlannerTest {
    private val today = 1_000L

    private fun question(id: String, topic: String, level: Int = 1) = GrammarQuestion(
        id = id,
        topicId = topic,
        level = level,
        sentence = "The man {who} called.",
        choices = listOf("who", "whom", "whose", "which"),
        rule = "règle",
        french = "traduction"
    )

    private fun topic(id: String, count: Int, level: (Int) -> Int = { 1 }) =
        GrammarTopic(id, "Thème $id", "", emptyList(), (1..count).map { question("$id-$it", id, level(it)) })

    private val topics = listOf(topic("a", 6, level = { if (it == 1) 3 else 1 }), topic("b", 6), topic("c", 6))
    private val planner = GrammarPlanner(topics)

    private fun state(due: Long, interval: Int = 10, lapses: Int = 0) =
        ReviewState(repetitions = 3, intervalDays = interval, easeFactor = 2.5, dueEpochDay = due, lapses = lapses)

    private fun reviewId(id: String) = GrammarQuestion.GRAMMAR_PREFIX + id

    private fun List<com.paulfvt.vocabtoeic.session.domain.Exercise.Grammar>.ids() = map { it.question.id }

    @Test
    fun `first day gives new questions from each topic in turn, within the level setting`() {
        val session = planner.daily(emptyMap(), emptySet(), today, allowNew = true, maxLevel = 2, Random(1))

        // a-1 est de niveau 3 : écarté par le réglage de niveau.
        assertEquals(listOf("a-2", "b-1", "c-1"), session.ids())
    }

    @Test
    fun `new questions already seen today are not offered again`() {
        val seenToday = setOf(reviewId("a-2"), reviewId("b-1"))
        val states = seenToday.associateWith { state(due = today + 1) }

        val session = planner.daily(states, seenToday, today, allowNew = true, maxLevel = 3, Random(1))

        assertEquals(GrammarPlanner.NEW_PER_DAY - 2, session.size)
    }

    @Test
    fun `no new question when new words are turned off, but due ones are still reviewed`() {
        val states = mapOf(reviewId("b-3") to state(due = today), reviewId("b-4") to state(due = today + 2))

        val session = planner.daily(states, emptySet(), today, allowNew = false, maxLevel = 3, Random(1))

        assertEquals(listOf("b-3"), session.ids())
    }

    @Test
    fun `due questions come first, oldest first, and are capped`() {
        val states = (1..6).associate { reviewId("c-$it") to state(due = today - it) }

        val session = planner.daily(states, emptySet(), today, allowNew = true, maxLevel = 3, Random(1))

        val due = session.take(GrammarPlanner.MAX_DUE_PER_DAY).ids()
        assertEquals(listOf("c-6", "c-5", "c-4", "c-3", "c-2"), due)
        assertEquals(GrammarPlanner.MAX_DUE_PER_DAY + GrammarPlanner.NEW_PER_DAY, session.size)
    }

    @Test
    fun `practice mixes the weakest seen questions with new ones from the topic only`() {
        val states = mapOf(
            reviewId("b-1") to state(due = today + 30, interval = 30),
            reviewId("b-2") to state(due = today + 1, interval = 1, lapses = 2),
            reviewId("b-3") to state(due = today + 1, interval = 1),
            reviewId("b-4") to state(due = today + 5, interval = 5)
        )

        val session = planner.practice("b", states, size = 4, Random(1))

        assertEquals(setOf("b-2", "b-3", "b-5", "b-6"), session.ids().toSet())
    }

    @Test
    fun `practice fills with seen questions when there are not enough new ones`() {
        val states = (1..5).associate { reviewId("a-$it") to state(due = today + it, interval = it) }

        val session = planner.practice("a", states, size = 4, Random(1))

        assertEquals(4, session.size)
        assertTrue("a-6" in session.ids())
        assertEquals(session.ids().toSet().size, session.size)
    }

    @Test
    fun `an exercise keeps every choice and the answer of the sentence`() {
        val exercise = planner.exercise(topics[1].questions[0], Random(3))

        assertEquals("who", exercise.sentence.answer)
        assertEquals(topics[1].questions[0].choices.toSet(), exercise.choices.toSet())
        assertEquals("Thème b", exercise.topicName)
    }
}
