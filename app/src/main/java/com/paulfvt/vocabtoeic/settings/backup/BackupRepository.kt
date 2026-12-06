package com.paulfvt.vocabtoeic.settings.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.paulfvt.vocabtoeic.core.database.CustomWordDao
import com.paulfvt.vocabtoeic.core.database.ReviewDao
import com.paulfvt.vocabtoeic.core.database.VocabDatabase
import com.paulfvt.vocabtoeic.core.database.entity.CustomWordEntity
import com.paulfvt.vocabtoeic.core.database.entity.ReviewLogEntity
import com.paulfvt.vocabtoeic.core.database.entity.ReviewStateEntity
import com.paulfvt.vocabtoeic.reminder.ReminderScheduler
import com.paulfvt.vocabtoeic.review.domain.LoggedAnswer
import com.paulfvt.vocabtoeic.review.domain.Rating
import com.paulfvt.vocabtoeic.review.domain.ReviewReplay
import com.paulfvt.vocabtoeic.session.data.SessionRepository
import com.paulfvt.vocabtoeic.settings.data.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@Singleton
class BackupRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val database: VocabDatabase,
    private val reviewDao: ReviewDao,
    private val customWordDao: CustomWordDao,
    private val sessions: SessionRepository,
    private val settings: SettingsRepository,
    private val reminder: ReminderScheduler,
    private val clock: Clock
) {
    // uri : fichier choisi par l'utilisateur dans le sélecteur de fichiers d'Android (aucune permission de stockage).
    suspend fun export(uri: Uri) = withContext(Dispatchers.IO) {
        val file = BackupFile(
            exportedAt = clock.millis(),
            answers = reviewDao.getAllLogs().map { BackupAnswer(it.wordId, it.exercise, it.answeredAt, it.rating) },
            customWords = customWordDao.getAll().map {
                BackupCustomWord(
                    it.id,
                    it.themeId,
                    it.english,
                    it.partOfSpeech,
                    it.translations,
                    it.exampleEnglish,
                    it.exampleFrench,
                    it.createdAt
                )
            },
            completedDays = sessions.completedDays.first().sorted(),
            settings = settings.settings.first()
        )
        context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(BackupFile.encode(file)) }
            ?: error("Fichier impossible à ouvrir")
    }

    suspend fun read(uri: Uri): BackupFile? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { BackupFile.decode(it.readText()) }
        }.getOrNull()
    }

    // Remplace toute la progression par celle de la sauvegarde (pas de fusion), puis recalcule l'état de chaque mot.
    suspend fun restore(file: BackupFile) {
        val states = ReviewReplay.replay(
            file.answers.map {
                LoggedAnswer(
                    it.wordId,
                    Instant.ofEpochMilli(it.answeredAt).atZone(clock.zone).toLocalDate().toEpochDay(),
                    Rating.fromValue(it.rating.coerceIn(0, 3))
                )
            }
        )
        database.withTransaction {
            reviewDao.deleteAllLogs()
            reviewDao.deleteAllStates()
            customWordDao.deleteAll()
            reviewDao.insertLogs(
                file.answers.map {
                    ReviewLogEntity(0, it.wordId, it.exercise, it.answeredAt, it.rating)
                }
            )
            states.forEach { (id, s) ->
                reviewDao.upsertState(
                    ReviewStateEntity(id, s.repetitions, s.intervalDays, s.easeFactor, s.dueEpochDay, s.lapses)
                )
            }
            file.customWords.forEach {
                customWordDao.upsert(
                    CustomWordEntity(
                        it.id,
                        it.themeId,
                        it.english,
                        it.partOfSpeech,
                        it.translations,
                        it.exampleEnglish,
                        it.exampleFrench,
                        it.createdAt
                    )
                )
            }
        }
        sessions.replaceCompletedDays(file.completedDays.toSet())
        settings.replaceAll(file.settings)
        if (file.settings.reminderEnabled) reminder.schedule(file.settings.reminderMinutes) else reminder.cancel()
    }
}
