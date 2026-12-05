package com.paulfvt.vocabtoeic.core.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class StreakTest {
    @Test
    fun `counts consecutive days including today`() {
        assertEquals(3, Streak.current(setOf(8L, 9L, 10L), today = 10))
    }

    @Test
    fun `today not done yet keeps yesterday's streak`() {
        assertEquals(2, Streak.current(setOf(8L, 9L), today = 10))
    }

    @Test
    fun `a missed day breaks the streak`() {
        assertEquals(0, Streak.current(setOf(7L, 8L), today = 10))
        assertEquals(1, Streak.current(setOf(5L, 6L, 10L), today = 10))
    }

    @Test
    fun `no session ever gives zero`() {
        assertEquals(0, Streak.current(emptySet(), today = 10))
    }
}
