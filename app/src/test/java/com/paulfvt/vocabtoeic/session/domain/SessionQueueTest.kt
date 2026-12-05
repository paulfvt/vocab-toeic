package com.paulfvt.vocabtoeic.session.domain

import com.paulfvt.vocabtoeic.core.domain.AnswerResult
import com.paulfvt.vocabtoeic.review.domain.Rating
import com.paulfvt.vocabtoeic.session.domain.TestVocab.word
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionQueueTest {
    private val words = (1..6).map { word("w$it") }

    @Test
    fun `a failed word comes back three exercises later as a flashcard`() {
        val queue = SessionQueue(words.map { Exercise.Writing(it) })
        queue.next(failedIds = setOf("w1"))

        assertEquals(6, queue.remaining)
        repeat(3) { queue.next() }
        val retry = queue.current as Exercise.Flashcard
        assertEquals("w1", retry.word.id)
        assertEquals(false, retry.englishFirst)
    }

    @Test
    fun `a failed word near the end comes back right away`() {
        val queue = SessionQueue(listOf(Exercise.Writing(words[0])))
        queue.next(failedIds = setOf("w1"))
        assertEquals("w1", (queue.current as Exercise.Flashcard).word.id)
    }

    @Test
    fun `a word is retried at most twice`() {
        val queue = SessionQueue(listOf(Exercise.Writing(words[0])))
        repeat(5) { queue.next(failedIds = setOf("w1")) }
        assertTrue(queue.isFinished)
        assertEquals(3, queue.done)
    }

    @Test
    fun `only the failed words of a pairs exercise come back`() {
        val queue = SessionQueue(listOf(Exercise.Pairs(words.take(5))))
        queue.next(failedIds = setOf("w2", "w4"))
        assertEquals(2, queue.remaining)
    }

    @Test
    fun `answers map to ratings`() {
        assertEquals(Rating.GOOD, ratingFor(AnswerResult.CORRECT))
        assertEquals(Rating.HARD, ratingFor(AnswerResult.ALMOST))
        assertEquals(Rating.HARD, ratingFor(AnswerResult.CORRECT, usedHint = true))
        assertEquals(Rating.AGAIN, ratingFor(AnswerResult.WRONG, usedHint = true))
    }
}
