package com.paulfvt.vocabtoeic.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnswerCheckerTest {
    @Test
    fun `case, spaces, accents and final period do not matter`() {
        assertEquals(AnswerResult.CORRECT, AnswerChecker.check("  Résumé. ", "résumé"))
        assertEquals(AnswerResult.CORRECT, AnswerChecker.check("RESUME", "résumé"))
        assertEquals(AnswerResult.CORRECT, AnswerChecker.check("in   charge of", "in charge of"))
        assertEquals(AnswerResult.CORRECT, AnswerChecker.check("day’s", "day's"))
    }

    @Test
    fun `one typo on a long word is almost right`() {
        assertEquals(AnswerResult.ALMOST, AnswerChecker.check("recieve", "receive"))
        assertEquals(AnswerResult.ALMOST, AnswerChecker.check("schedul", "schedule"))
        assertEquals(AnswerResult.ALMOST, AnswerChecker.check("invioce", "invoice"))
    }

    @Test
    fun `one typo on a short word is wrong`() {
        assertEquals(AnswerResult.WRONG, AnswerChecker.check("land", "lend"))
        assertEquals(AnswerResult.WRONG, AnswerChecker.check("hirre", "hire"))
    }

    @Test
    fun `two typos or empty answer are wrong`() {
        assertEquals(AnswerResult.WRONG, AnswerChecker.check("reseve", "receive"))
        assertEquals(AnswerResult.WRONG, AnswerChecker.check("   ", "receive"))
    }

    @Test
    fun `edit distance counts a swap as one`() {
        assertEquals(1, AnswerChecker.editDistance("ab", "ba"))
        assertEquals(3, AnswerChecker.editDistance("kitten", "sitting"))
    }

    @Test
    fun `duplicates are found whatever the case and accents`() {
        val words = listOf("résumé", "deadline", "in charge of")
        assertEquals("résumé", findDuplicate("Resume", words) { it })
        assertEquals("in charge of", findDuplicate(" In  Charge of ", words) { it })
        assertNull(findDuplicate("deadlines", words) { it })
    }
}
