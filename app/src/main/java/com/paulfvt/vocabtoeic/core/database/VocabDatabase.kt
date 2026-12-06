package com.paulfvt.vocabtoeic.core.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.paulfvt.vocabtoeic.core.database.entity.CustomWordEntity
import com.paulfvt.vocabtoeic.core.database.entity.ReviewLogEntity
import com.paulfvt.vocabtoeic.core.database.entity.ReviewStateEntity
import com.paulfvt.vocabtoeic.core.database.entity.ThemeEntity
import com.paulfvt.vocabtoeic.core.database.entity.TrapEntity
import com.paulfvt.vocabtoeic.core.database.entity.TrapItemEntity
import com.paulfvt.vocabtoeic.core.database.entity.WordEntity
import com.paulfvt.vocabtoeic.core.database.entity.WordFamilyEntity

// Toute modification d'une entité impose d'augmenter cette version et d'écrire une migration testée.
// Le schéma de chaque version est exporté dans app/schemas/.
const val DATABASE_VERSION = 2

@Database(
    version = DATABASE_VERSION,
    entities = [
        ThemeEntity::class,
        WordEntity::class,
        WordFamilyEntity::class,
        TrapEntity::class,
        TrapItemEntity::class,
        ReviewLogEntity::class,
        ReviewStateEntity::class,
        // Version 2 : mots ajoutés par l'utilisateur (phase 6).
        CustomWordEntity::class
    ],
    // Migration générée par Room (ajout d'une table seulement), testée dans MigrationTest.
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
@TypeConverters(Converters::class)
abstract class VocabDatabase : RoomDatabase() {
    abstract fun vocabDao(): VocabDao

    abstract fun reviewDao(): ReviewDao

    abstract fun customWordDao(): CustomWordDao

    companion object {
        fun build(context: Context): VocabDatabase =
            Room.databaseBuilder(context, VocabDatabase::class.java, "vocab.db").build()
    }
}
