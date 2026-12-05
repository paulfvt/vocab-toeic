package com.paulfvt.vocabtoeic.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Tables du vocabulaire embarqué : entièrement remplacées à chaque nouvelle version du fichier de vocabulaire.
// La progression (review_log, review_state) n'est jamais touchée par cet import.

@Entity(tableName = "theme")
data class ThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    // Ordre d'affichage, celui du fichier de vocabulaire.
    val position: Int
)

@Entity(tableName = "word", indices = [Index("themeId")])
data class WordEntity(
    @PrimaryKey val id: String,
    val themeId: String,
    val english: String,
    val partOfSpeech: String,
    val translations: List<String>,
    // 1 (vers 600 points au TOEIC), 2 (vers 750), 3 (vers 850 et plus).
    val level: Int,
    // Le trou de la phrase à trou est entre accolades : « The meeting has been {scheduled} for Monday. »
    val exampleEnglish: String,
    val exampleFrench: String,
    val prepositionAnswer: String?,
    val prepositionSentence: String?
)

// Autres formes de la même racine (employ → employee, employment) : mauvais choix de l'exercice « bonne forme ».
@Entity(tableName = "word_family", primaryKeys = ["wordId", "position"])
data class WordFamilyEntity(val wordId: String, val position: Int, val english: String, val partOfSpeech: String)

// Groupe de mots qu'on confond (affect / effect) ou de faux amis (actually / currently).
@Entity(tableName = "trap")
data class TrapEntity(@PrimaryKey val id: String, val kind: String, val explanation: String)

@Entity(tableName = "trap_item", primaryKeys = ["trapId", "position"])
data class TrapItemEntity(
    val trapId: String,
    val position: Int,
    val english: String,
    val french: String,
    val sentence: String
)
