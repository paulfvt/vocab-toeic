package com.paulfvt.vocabtoeic.reminder

import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTimeTest {
    private val paris = ZoneId.of("Europe/Paris")

    @Test
    fun `reminder later today stays today`() {
        val now = ZonedDateTime.of(2026, 12, 6, 8, 0, 0, 0, paris)
        assertEquals(ZonedDateTime.of(2026, 12, 6, 19, 0, 0, 0, paris), nextReminder(now, 19 * 60))
    }

    @Test
    fun `reminder already passed goes to tomorrow`() {
        val now = ZonedDateTime.of(2026, 12, 6, 19, 0, 0, 0, paris)
        assertEquals(ZonedDateTime.of(2026, 12, 7, 19, 0, 0, 0, paris), nextReminder(now, 19 * 60))
    }

    @Test
    fun `daylight saving change keeps the local hour`() {
        // Nuit du 28 au 29 mars 2026 : passage à l'heure d'été.
        val now = ZonedDateTime.of(2026, 3, 28, 20, 0, 0, 0, paris)
        val next = nextReminder(now, 19 * 60)
        assertEquals(19, next.hour)
        assertEquals(29, next.dayOfMonth)
    }
}
