package com.paulfvt.vocabtoeic.session.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.room.withTransaction
import com.paulfvt.vocabtoeic.core.database.CustomWordDao
import com.paulfvt.vocabtoeic.core.database.ReviewDao
import com.paulfvt.vocabtoeic.core.database.VocabDao
import com.paulfvt.vocabtoeic.core.database.VocabDatabase
import com.paulfvt.vocabtoeic.core.database.entity.CustomWordEntity
import com.paulfvt.vocabtoeic.core.database.entity.ReviewLogEntity
import com.paulfvt.vocabtoeic.core.database.entity.ReviewStateEntity
import com.paulfvt.vocabtoeic.review.domain.LoggedAnswer
import com.paulfvt.vocabtoeic.review.domain.Rating
import com.paulfvt.vocabtoeic.review.domain.ReviewReplay
import com.paulfvt.vocabtoeic.review.domain.ReviewState
import com.paulfvt.vocabtoeic.session.domain.FamilyMember
import com.paulfvt.vocabtoeic.session.domain.Preposition
import com.paulfvt.vocabtoeic.session.domain.Trap
import com.paulfvt.vocabtoeic.session.domain.TrapItem
import com.paulfvt.vocabtoeic.session.domain.TrapKind
import com.paulfvt.vocabtoeic.session.domain.VocabWord
import com.paulfvt.vocabtoeic.session.domain.mergeVocabulary
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class Vocabulary(val words: List<VocabWord>, val traps: List<Trap>)

// Point d'accès unique aux mots et à la progression pour la séance.
@Singleton
class SessionRepository @Inject constructor(
    private val database: VocabDatabase,
    private val vocabDao: VocabDao,
    private val customWordDao: CustomWordDao,
    private val reviewDao: ReviewDao,
    private val preferences: DataStore<Preferences>,
    private val clock: Clock
) {
    fun today(): Long = LocalDate.now(clock).toEpochDay()

    suspend fun loadVocabulary(): Vocabulary {
        val families = vocabDao.getWordFamilies().groupBy { it.wordId }
        val words = vocabDao.getWords().map { word ->
            VocabWord(
                id = word.id,
                themeId = word.themeId,
                english = word.english,
                partOfSpeech = word.partOfSpeech,
                translations = word.translations,
                level = word.level,
                exampleEnglish = word.exampleEnglish,
                exampleFrench = word.exampleFrench,
                family = families[word.id].orEmpty().map { FamilyMember(it.english, it.partOfSpeech) },
                preposition = word.prepositionAnswer?.let { answer ->
                    word.prepositionSentence?.let { Preposition(answer, it) }
                }
            )
        }
        val items = vocabDao.getTrapItems().groupBy { it.trapId }
        val traps = vocabDao.getTraps().map { trap ->
            Trap(
                id = trap.id,
                kind = if (trap.kind == "false-friend") TrapKind.FALSE_FRIEND else TrapKind.CONFUSABLE,
                explanation = trap.explanation,
                items = items[trap.id].orEmpty().map { TrapItem(it.english, it.french, it.sentence) }
            )
        }
        val custom = customWordDao.getAll().map { it.toDomain() }
        return Vocabulary(mergeVocabulary(words, custom), traps)
    }

    // Vocabulaire rechargé à la fin de l'import du vocabulaire embarqué (premier lancement, mise à jour) et à chaque
    // ajout, modification ou suppression d'un mot personnel.
    fun observeVocabulary(): Flow<Vocabulary> =
        combine(vocabDao.observeWordCount(), customWordDao.observeAll()) { _, _ -> Unit }.map { loadVocabulary() }

    suspend fun states(): Map<String, ReviewState> = reviewDao.getStates().associate { it.wordId to it.toDomain() }

    fun observeStates(): Flow<Map<String, ReviewState>> =
        reviewDao.observeStates().map { list -> list.associate { it.wordId to it.toDomain() } }

    suspend fun firstSeenToday(): Set<String> {
        val startOfDay = LocalDate.now(clock).atStartOfDay(clock.zone).toInstant().toEpochMilli()
        return reviewDao.getFirstSeenSince(startOfDay).toSet()
    }

    // Enregistre une réponse puis recalcule l'état du mot depuis tout son historique (review_log fait foi).
    suspend fun recordAnswer(id: String, exercise: String, rating: Rating) {
        val now = clock.instant()
        database.withTransaction {
            reviewDao.insertLog(
                ReviewLogEntity(
                    wordId = id,
                    exercise = exercise,
                    answeredAt = now.toEpochMilli(),
                    rating = rating.value
                )
            )
            val answers = reviewDao.getLogs(id).map {
                LoggedAnswer(id, epochDay(it.answeredAt), Rating.fromValue(it.rating))
            }
            val state = ReviewReplay.replay(answers).getValue(id)
            reviewDao.upsertState(
                ReviewStateEntity(
                    id,
                    state.repetitions,
                    state.intervalDays,
                    state.easeFactor,
                    state.dueEpochDay,
                    state.lapses
                )
            )
        }
    }

    val completedDays: Flow<Set<Long>> =
        preferences.data.map { prefs -> prefs[COMPLETED_DAYS].orEmpty().mapNotNull { it.toLongOrNull() }.toSet() }

    suspend fun markTodayCompleted() {
        preferences.edit { it[COMPLETED_DAYS] = it[COMPLETED_DAYS].orEmpty() + today().toString() }
    }

    suspend fun replaceCompletedDays(days: Set<Long>) {
        preferences.edit { it[COMPLETED_DAYS] = days.map(Long::toString).toSet() }
    }

    private fun epochDay(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(clock.zone).toLocalDate().toEpochDay()

    private fun CustomWordEntity.toDomain() = VocabWord(
        id = id,
        themeId = themeId,
        english = english,
        partOfSpeech = partOfSpeech,
        translations = translations,
        // Les mots personnels arrivent en premier parmi les nouveaux mots.
        level = 1,
        exampleEnglish = exampleEnglish,
        exampleFrench = exampleFrench
    )

    private fun ReviewStateEntity.toDomain() = ReviewState(repetitions, intervalDays, easeFactor, dueEpochDay, lapses)

    private companion object {
        // Jours (depuis 1970) où la séance du jour a été terminée : sert à la streak.
        val COMPLETED_DAYS = stringSetPreferencesKey("completed_days")
    }
}
