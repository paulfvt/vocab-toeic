package com.paulfvt.vocabtoeic.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Mot ajouté par l'utilisateur. Table à part : l'import du vocabulaire embarqué n'y touche jamais.
@Entity(tableName = "custom_word")
data class CustomWordEntity(
    // « custom-<horodatage> », pour ne jamais croiser un identifiant du vocabulaire embarqué.
    @PrimaryKey val id: String,
    val themeId: String,
    val english: String,
    val partOfSpeech: String,
    val translations: List<String>,
    // Phrase avec le mot entre accolades, facultative.
    val exampleEnglish: String?,
    val exampleFrench: String?,
    // Instant de création, en millisecondes depuis 1970 (UTC).
    val createdAt: Long
)
