package com.paulfvt.vocabtoeic.review.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewReplayTest {
    @Test
    fun `answers of the same day count once, with the worst rating`() {
        val states = ReviewReplay.replay(
            listOf(
                LoggedAnswer("apply", 100, Rating.GOOD),
                LoggedAnswer("apply", 100, Rating.AGAIN),
                LoggedAnswer("apply", 100, Rating.GOOD)
            )
        )
        assertEquals(Sm2.schedule(null, Rating.AGAIN, 100), states["apply"])
    }

    @Test
    fun `replay matches scheduling day by day, whatever the log order`() {
        val expected = Sm2.schedule(Sm2.schedule(null, Rating.GOOD, 100), Rating.EASY, 101)
        val states = ReviewReplay.replay(
            listOf(
                LoggedAnswer("hire", 101, Rating.EASY),
                LoggedAnswer("hire", 100, Rating.GOOD),
                LoggedAnswer("staff", 100, Rating.HARD)
            )
        )
        assertEquals(expected, states["hire"])
        assertEquals(Sm2.schedule(null, Rating.HARD, 100), states["staff"])
    }

    @Test
    fun `no answers gives no state`() {
        assertEquals(emptyMap<String, ReviewState>(), ReviewReplay.replay(emptyList()))
    }
}
