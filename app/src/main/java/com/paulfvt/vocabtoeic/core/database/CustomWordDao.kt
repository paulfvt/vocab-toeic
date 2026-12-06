package com.paulfvt.vocabtoeic.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.paulfvt.vocabtoeic.core.database.entity.CustomWordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomWordDao {
    @Query("SELECT * FROM custom_word ORDER BY createdAt")
    suspend fun getAll(): List<CustomWordEntity>

    @Query("SELECT * FROM custom_word ORDER BY createdAt")
    fun observeAll(): Flow<List<CustomWordEntity>>

    @Upsert
    suspend fun upsert(word: CustomWordEntity)

    @Delete
    suspend fun delete(word: CustomWordEntity)

    @Query("DELETE FROM custom_word")
    suspend fun deleteAll()
}
