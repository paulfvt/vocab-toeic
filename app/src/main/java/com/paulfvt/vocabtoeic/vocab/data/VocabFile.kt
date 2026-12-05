package com.paulfvt.vocabtoeic.vocab.data

import com.paulfvt.vocabtoeic.core.database.entity.ThemeEntity
import com.paulfvt.vocabtoeic.core.database.entity.TrapEntity
import com.paulfvt.vocabtoeic.core.database.entity.TrapItemEntity
import com.paulfvt.vocabtoeic.core.database.entity.WordEntity
import com.paulfvt.vocabtoeic.core.database.entity.WordFamilyEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Structure de assets/vocab/vocab.json, produit et validé par tools/vocab/validate.py.

@Serializable
data class VocabFile(val version: Int, val themes: List<ThemeFile>, val traps: List<TrapDto>)

@Serializable
data class ThemeFile(val theme: ThemeDto, val words: List<WordDto>)

@Serializable
data class ThemeDto(val id: String, val name: String)

@Serializable
data class WordDto(
    val id: String,
    val en: String,
    val pos: String,
    val fr: List<String>,
    val level: Int,
    val example: ExampleDto,
    val family: List<FamilyMemberDto> = emptyList(),
    val preposition: PrepositionDto? = null
)

@Serializable
data class ExampleDto(val en: String, val fr: String)

@Serializable
data class FamilyMemberDto(val en: String, val pos: String)

@Serializable
data class PrepositionDto(val answer: String, val sentence: String)

@Serializable
data class TrapDto(val id: String, val kind: String, val explanation: String, val items: List<TrapItemDto>)

@Serializable
data class TrapItemDto(val en: String, val fr: String, val sentence: String)

// Lignes à écrire en base pour un fichier de vocabulaire.
data class VocabRows(
    val themes: List<ThemeEntity>,
    val words: List<WordEntity>,
    val families: List<WordFamilyEntity>,
    val traps: List<TrapEntity>,
    val trapItems: List<TrapItemEntity>
)

private val json = Json { ignoreUnknownKeys = true }

fun parseVocabFile(text: String): VocabFile = json.decodeFromString(text)

fun VocabFile.toRows(): VocabRows {
    val words = themes.flatMap { file ->
        file.words.map { word ->
            WordEntity(
                id = word.id,
                themeId = file.theme.id,
                english = word.en,
                partOfSpeech = word.pos,
                translations = word.fr,
                level = word.level,
                exampleEnglish = word.example.en,
                exampleFrench = word.example.fr,
                prepositionAnswer = word.preposition?.answer,
                prepositionSentence = word.preposition?.sentence
            )
        }
    }
    return VocabRows(
        themes = themes.mapIndexed { index, file -> ThemeEntity(file.theme.id, file.theme.name, index) },
        words = words,
        families = themes.flatMap { it.words }.flatMap { word ->
            word.family.mapIndexed { index, member -> WordFamilyEntity(word.id, index, member.en, member.pos) }
        },
        traps = traps.map { TrapEntity(it.id, it.kind, it.explanation) },
        trapItems = traps.flatMap { trap ->
            trap.items.mapIndexed { index, item -> TrapItemEntity(trap.id, index, item.en, item.fr, item.sentence) }
        }
    )
}
