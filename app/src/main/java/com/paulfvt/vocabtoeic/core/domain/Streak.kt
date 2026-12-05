package com.paulfvt.vocabtoeic.core.domain

// Nombre de jours d'affilée avec la séance du jour terminée. Aujourd'hui pas encore fait ne casse pas la série :
// elle se compte alors jusqu'à hier. Les jours sont en jours depuis 1970, dans le fuseau du téléphone.
object Streak {
    fun current(completedDays: Set<Long>, today: Long): Int {
        var day = if (today in completedDays) today else today - 1
        var count = 0
        while (day in completedDays) {
            count++
            day--
        }
        return count
    }
}
