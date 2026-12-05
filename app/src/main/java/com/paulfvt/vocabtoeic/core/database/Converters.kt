package com.paulfvt.vocabtoeic.core.database

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

// SQLite ne stocke pas de listes : les traductions d'un mot sont enregistrées en texte JSON.
class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = Json.decodeFromString(value)
}
