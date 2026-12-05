package com.paulfvt.vocabtoeic.review.domain

// Une réponse enregistrée (ligne de review_log), réduite à ce qui compte pour la répétition espacée.
data class LoggedAnswer(val itemId: String, val epochDay: Long, val rating: Rating)

// Recalcule l'état de chaque mot depuis l'historique des réponses : review_state n'est qu'un cache de ce calcul.
//
// Un mot peut être vu plusieurs fois dans la même journée (présentation puis exercice, ou nouvel essai après une
// erreur). Seule la plus mauvaise note du jour compte, une seule fois : sinon deux réponses justes le même jour
// feraient grimper l'intervalle sans vrai espacement.
object ReviewReplay {
    fun dailyRating(answers: List<Rating>): Rating = answers.minBy { it.value }

    fun replay(answers: List<LoggedAnswer>): Map<String, ReviewState> = answers
        .groupBy { it.itemId }
        .mapValues { (_, itemAnswers) ->
            itemAnswers
                .groupBy { it.epochDay }
                .toSortedMap()
                .entries
                .fold(null as ReviewState?) { state, (day, dayAnswers) ->
                    Sm2.schedule(state, dailyRating(dayAnswers.map { it.rating }), day)
                }!!
        }
}
