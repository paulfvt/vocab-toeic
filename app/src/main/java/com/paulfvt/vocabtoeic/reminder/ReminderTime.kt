package com.paulfvt.vocabtoeic.reminder

import java.time.LocalTime
import java.time.ZonedDateTime

// Prochain déclenchement du rappel quotidien : aujourd'hui à l'heure choisie si elle n'est pas passée, sinon demain.
fun nextReminder(now: ZonedDateTime, minutesOfDay: Int): ZonedDateTime {
    val time = LocalTime.of(minutesOfDay / 60, minutesOfDay % 60)
    // atDate + fuseau : au changement d'heure, Java décale l'heure qui n'existe pas plutôt que d'échouer.
    val today = now.toLocalDate().atTime(time).atZone(now.zone)
    return if (today.isAfter(now)) today else now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
}
