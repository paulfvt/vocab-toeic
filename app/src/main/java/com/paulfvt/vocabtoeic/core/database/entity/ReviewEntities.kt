package com.paulfvt.vocabtoeic.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Progression. Pas de clé étrangère vers « word » : l'import remplace les mots, il ne doit jamais effacer la
// progression. Un mot retiré du vocabulaire garde simplement ses lignes, ignorées.

// Chaque réponse donnée : la source de vérité, dont review_state peut être recalculé.
@Entity(tableName = "review_log", indices = [Index("wordId"), Index("answeredAt")])
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordId: String,
    // Exercice qui a produit la réponse (flashcard, paires, écriture…).
    val exercise: String,
    // Instant de la réponse, en millisecondes depuis 1970 (UTC).
    val answeredAt: Long,
    // 0 À revoir, 1 Difficile, 2 Bien, 3 Facile.
    val rating: Int
)

// État de répétition espacée (SM-2) de chaque mot déjà vu : un cache recalculable depuis review_log.
@Entity(tableName = "review_state", indices = [Index("dueEpochDay")])
data class ReviewStateEntity(
    @PrimaryKey val wordId: String,
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Double,
    // Jour de la prochaine révision (nombre de jours depuis le 1er janvier 1970, dans le fuseau du téléphone).
    val dueEpochDay: Long,
    val lapses: Int
)
