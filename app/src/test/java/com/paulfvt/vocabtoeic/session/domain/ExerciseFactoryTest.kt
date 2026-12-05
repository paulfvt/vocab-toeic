package com.paulfvt.vocabtoeic.session.domain

import com.paulfvt.vocabtoeic.session.domain.TestVocab.word
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseFactoryTest {
    private val employee = word(
        "employee",
        example = "All {employees} wear a badge.",
        family = listOf("employ", "employment", "employer")
    )
    private val others = listOf("salary", "bonus", "staff", "intern").map { word(it) }
    private val factory = ExerciseFactory(listOf(employee) + others, listOf(TestVocab.affectEffect))

    @Test
    fun `gap sentence is split around the braces`() {
        val sentence = GapSentence.parse("The meeting has been {scheduled} for Monday.")!!
        assertEquals("The meeting has been ", sentence.before)
        assertEquals("scheduled", sentence.answer)
        assertEquals(" for Monday.", sentence.after)
        assertEquals("The meeting has been scheduled for Monday.", sentence.full)
        assertNull(GapSentence.parse("No gap here."))
    }

    @Test
    fun `gap fill takes wrong choices from the word family first`() {
        val exercise = factory.gapFill(employee, Random(1))!!
        assertEquals(4, exercise.choices.size)
        assertTrue("employees" in exercise.choices)
        assertEquals(setOf("employ", "employment", "employer", "employees"), exercise.choices.toSet())
    }

    @Test
    fun `gap fill completes with words of the same theme and never repeats the answer`() {
        val exercise = factory.gapFill(others.first(), Random(2))!!
        assertEquals(4, exercise.choices.size)
        assertEquals(4, exercise.choices.map { it.lowercase() }.toSet().size)
        assertEquals(1, exercise.choices.count { it == "salary" })
    }

    @Test
    fun `gap fill uses confusable words from traps`() {
        val affect = word("affect", pos = "verb", example = "The strike will {affect} deliveries.")
        val exercise = ExerciseFactory(
            listOf(affect) + others,
            listOf(TestVocab.affectEffect)
        ).gapFill(affect, Random(3))!!
        assertTrue("effect" in exercise.choices)
    }

    @Test
    fun `gap fill is impossible without example or without enough words`() {
        assertNull(factory.gapFill(word("custom", example = null), Random(1)))
        val lonely = word("alone")
        assertNull(ExerciseFactory(listOf(lonely), emptyList()).gapFill(lonely, Random(1)))
    }

    @Test
    fun `word form only offers forms of the family`() {
        val exercise = factory.wordForm(employee, Random(4))!!
        assertEquals(ChoiceKind.WORD_FORM, exercise.kind)
        assertEquals(setOf("employ", "employment", "employer", "employees"), exercise.choices.toSet())
        assertNull(factory.wordForm(others.first(), Random(4)))
    }

    @Test
    fun `preposition offers the answer and three other prepositions`() {
        val comply = word("comply", preposition = Preposition("with", "Comply {with} the rules."))
        val exercise = factory.preposition(comply, Random(5))!!
        assertEquals(4, exercise.choices.size)
        assertTrue("with" in exercise.choices)
        assertTrue(exercise.choices.all { it in ExerciseFactory.PREPOSITIONS })
    }

    @Test
    fun `trap offers every word of the group`() {
        val exercise = factory.trap(TestVocab.affectEffect, Random(6))
        assertNotNull(exercise)
        assertEquals(setOf("affect", "effect"), exercise!!.choices.toSet())
        assertTrue(exercise.sentence.answer in exercise.choices)
        assertEquals(listOf("trap:affect-effect"), exercise.reviewIds)
    }
}
