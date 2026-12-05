package com.paulfvt.vocabtoeic.review.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class Sm2Test {
    private val today = 20_000L

    @Test
    fun `first good answer comes back tomorrow, then in 3 days, then grows with ease`() {
        val first = Sm2.schedule(null, Rating.GOOD, today)
        assertEquals(1, first.intervalDays)
        assertEquals(today + 1, first.dueEpochDay)

        val second = Sm2.schedule(first, Rating.GOOD, today + 1)
        assertEquals(3, second.intervalDays)

        val third = Sm2.schedule(second, Rating.GOOD, today + 4)
        // 3 × 2,5 = 7,5 arrondi à 8.
        assertEquals(8, third.intervalDays)
        assertEquals(today + 12, third.dueEpochDay)
        assertEquals(Sm2.INITIAL_EASE, third.easeFactor, 0.0)
    }

    @Test
    fun `again resets repetitions, counts a lapse and lowers ease`() {
        val learned = ReviewState(repetitions = 4, intervalDays = 30, easeFactor = 2.5, dueEpochDay = today, lapses = 0)
        val failed = Sm2.schedule(learned, Rating.AGAIN, today)

        assertEquals(0, failed.repetitions)
        assertEquals(1, failed.intervalDays)
        assertEquals(1, failed.lapses)
        assertEquals(2.3, failed.easeFactor, 1e-9)
        assertEquals(today + 1, failed.dueEpochDay)
    }

    @Test
    fun `ease never drops below the minimum`() {
        var state: ReviewState? = null
        repeat(20) { state = Sm2.schedule(state, Rating.AGAIN, today) }
        assertEquals(Sm2.MIN_EASE, state!!.easeFactor, 0.0)
    }

    @Test
    fun `hard grows slower than good, easy faster`() {
        val base = ReviewState(repetitions = 3, intervalDays = 10, easeFactor = 2.5, dueEpochDay = today, lapses = 0)
        val hard = Sm2.schedule(base, Rating.HARD, today).intervalDays
        val good = Sm2.schedule(base, Rating.GOOD, today).intervalDays
        val easy = Sm2.schedule(base, Rating.EASY, today).intervalDays

        assertEquals(12, hard)
        assertEquals(25, good)
        assertEquals(33, easy)
    }

    @Test
    fun `hard on a small interval still adds at least one day`() {
        val base = ReviewState(repetitions = 2, intervalDays = 1, easeFactor = 1.3, dueEpochDay = today, lapses = 0)
        assertEquals(2, Sm2.schedule(base, Rating.HARD, today).intervalDays)
    }

    @Test
    fun `easy new word starts at 4 days`() {
        assertEquals(4, Sm2.schedule(null, Rating.EASY, today).intervalDays)
    }

    @Test
    fun `status follows the interval`() {
        fun state(interval: Int) = ReviewState(1, interval, 2.5, today, 0)
        assertEquals(WordStatus.NEW, WordStatus.of(null))
        assertEquals(WordStatus.LEARNING, WordStatus.of(state(6)))
        assertEquals(WordStatus.REVIEWING, WordStatus.of(state(7)))
        assertEquals(WordStatus.MASTERED, WordStatus.of(state(21)))
    }
}
