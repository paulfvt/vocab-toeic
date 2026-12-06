package com.paulfvt.vocabtoeic.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.paulfvt.vocabtoeic.core.database.entity.ReviewLogEntity
import com.paulfvt.vocabtoeic.core.database.entity.ReviewStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Insert
    suspend fun insertLog(log: ReviewLogEntity)

    @Query("SELECT * FROM review_log WHERE wordId = :id ORDER BY answeredAt")
    suspend fun getLogs(id: String): List<ReviewLogEntity>

    @Upsert
    suspend fun upsertState(state: ReviewStateEntity)

    @Query("SELECT * FROM review_state")
    suspend fun getStates(): List<ReviewStateEntity>

    @Query("SELECT * FROM review_state")
    fun observeStates(): Flow<List<ReviewStateEntity>>

    // Mots et pièges dont la toute première réponse date d'aujourd'hui (depuis :startOfDay, en millisecondes UTC).
    @Query("SELECT wordId FROM review_log GROUP BY wordId HAVING MIN(answeredAt) >= :startOfDay")
    suspend fun getFirstSeenSince(startOfDay: Long): List<String>

    // Notes des réponses depuis :since (ms UTC), flashcards exclues : ce sont des auto-évaluations.
    @Query("SELECT rating FROM review_log WHERE answeredAt >= :since AND exercise != 'flashcard'")
    fun observeRatingsSince(since: Long): Flow<List<Int>>

    @Query("SELECT * FROM review_log ORDER BY answeredAt")
    suspend fun getAllLogs(): List<ReviewLogEntity>

    @Insert
    suspend fun insertLogs(logs: List<ReviewLogEntity>)

    @Query("DELETE FROM review_log")
    suspend fun deleteAllLogs()

    @Query("DELETE FROM review_state")
    suspend fun deleteAllStates()
}
