package com.paulfvt.vocabtoeic.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.paulfvt.vocabtoeic.core.database.entity.ThemeEntity
import com.paulfvt.vocabtoeic.core.database.entity.TrapEntity
import com.paulfvt.vocabtoeic.core.database.entity.TrapItemEntity
import com.paulfvt.vocabtoeic.core.database.entity.WordEntity
import com.paulfvt.vocabtoeic.core.database.entity.WordFamilyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {
    @Query("SELECT COUNT(*) FROM word")
    fun observeWordCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM theme")
    fun observeThemeCount(): Flow<Int>

    @Query("DELETE FROM trap_item")
    suspend fun deleteTrapItems()

    @Query("DELETE FROM trap")
    suspend fun deleteTraps()

    @Query("DELETE FROM word_family")
    suspend fun deleteWordFamilies()

    @Query("DELETE FROM word")
    suspend fun deleteWords()

    @Query("DELETE FROM theme")
    suspend fun deleteThemes()

    @Insert
    suspend fun insertThemes(themes: List<ThemeEntity>)

    @Insert
    suspend fun insertWords(words: List<WordEntity>)

    @Insert
    suspend fun insertWordFamilies(members: List<WordFamilyEntity>)

    @Insert
    suspend fun insertTraps(traps: List<TrapEntity>)

    @Insert
    suspend fun insertTrapItems(items: List<TrapItemEntity>)

    @Query("SELECT * FROM theme ORDER BY position")
    suspend fun getThemes(): List<ThemeEntity>

    @Query("SELECT * FROM theme ORDER BY position")
    fun observeThemes(): Flow<List<ThemeEntity>>

    // Ordre du vocabulaire : thème par thème, puis dans l'ordre du fichier (rowid = ordre d'insertion).
    @Query("SELECT word.* FROM word JOIN theme ON theme.id = word.themeId ORDER BY theme.position, word.rowid")
    suspend fun getWords(): List<WordEntity>

    @Query("SELECT * FROM word_family ORDER BY wordId, position")
    suspend fun getWordFamilies(): List<WordFamilyEntity>

    @Query("SELECT * FROM trap ORDER BY rowid")
    suspend fun getTraps(): List<TrapEntity>

    @Query("SELECT * FROM trap_item ORDER BY trapId, position")
    suspend fun getTrapItems(): List<TrapItemEntity>
}
