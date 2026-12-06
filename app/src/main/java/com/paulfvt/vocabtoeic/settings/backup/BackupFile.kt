package com.paulfvt.vocabtoeic.settings.backup

import com.paulfvt.vocabtoeic.settings.data.AppSettings
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Contenu d'un fichier de sauvegarde : la progression (historique des réponses), les mots personnels, les jours de
// séance faite et les réglages. Le vocabulaire embarqué n'y est pas : il est dans l'app. L'état de répétition
// espacée non plus : c'est un cache, recalculé depuis l'historique à la restauration.
@Serializable
data class BackupFile(
    val format: Int = FORMAT,
    val exportedAt: Long,
    val answers: List<BackupAnswer>,
    val customWords: List<BackupCustomWord>,
    val completedDays: List<Long>,
    val settings: AppSettings
) {
    companion object {
        // À augmenter si la structure change, en gardant la lecture des anciennes versions.
        const val FORMAT = 1

        private val json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

        fun encode(file: BackupFile): String = json.encodeToString(serializer(), file)

        // null si le fichier n'est pas une sauvegarde de l'app ou vient d'une version plus récente.
        fun decode(text: String): BackupFile? = runCatching { json.decodeFromString(serializer(), text) }
            .getOrNull()
            ?.takeIf { it.format <= FORMAT }
    }
}

@Serializable
data class BackupAnswer(val wordId: String, val exercise: String, val answeredAt: Long, val rating: Int)

@Serializable
data class BackupCustomWord(
    val id: String,
    val themeId: String,
    val english: String,
    val partOfSpeech: String,
    val translations: List<String>,
    val exampleEnglish: String? = null,
    val exampleFrench: String? = null,
    val createdAt: Long
)
