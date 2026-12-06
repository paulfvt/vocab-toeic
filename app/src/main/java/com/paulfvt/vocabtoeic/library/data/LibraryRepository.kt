package com.paulfvt.vocabtoeic.library.data

import com.paulfvt.vocabtoeic.core.database.CustomWordDao
import com.paulfvt.vocabtoeic.core.database.VocabDao
import com.paulfvt.vocabtoeic.core.database.entity.CustomWordEntity
import com.paulfvt.vocabtoeic.library.domain.DraftCheck
import com.paulfvt.vocabtoeic.review.domain.ReviewState
import com.paulfvt.vocabtoeic.session.data.SessionRepository
import com.paulfvt.vocabtoeic.session.domain.CUSTOM_ID_PREFIX
import com.paulfvt.vocabtoeic.session.domain.VocabWord
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class ThemeInfo(val id: String, val name: String)

data class Library(val themes: List<ThemeInfo>, val words: List<VocabWord>, val states: Map<String, ReviewState>)

@Singleton
class LibraryRepository @Inject constructor(
    private val sessions: SessionRepository,
    private val vocabDao: VocabDao,
    private val customWordDao: CustomWordDao,
    private val clock: Clock
) {
    fun observeLibrary(): Flow<Library> = combine(
        vocabDao.observeThemes(),
        sessions.observeVocabulary(),
        sessions.observeStates()
    ) { themes, vocabulary, states ->
        Library(themes.map { ThemeInfo(it.id, it.name) }, vocabulary.words, states)
    }

    // Crée le mot (editingId = null) ou modifie un mot personnel existant, sans toucher à sa progression.
    suspend fun saveCustomWord(
        editingId: String?,
        partOfSpeech: String,
        themeId: String,
        valid: DraftCheck.Valid
    ): String {
        val existing = editingId?.let { id -> customWordDao.getAll().firstOrNull { it.id == id } }
        val now = clock.millis()
        val word = CustomWordEntity(
            id = existing?.id ?: "$CUSTOM_ID_PREFIX$now",
            themeId = themeId,
            english = valid.english,
            partOfSpeech = partOfSpeech,
            translations = valid.translations,
            exampleEnglish = valid.exampleWithGap,
            exampleFrench = valid.exampleFrench,
            createdAt = existing?.createdAt ?: now
        )
        customWordDao.upsert(word)
        return word.id
    }

    // La progression du mot (review_log) est gardée : rien ne la relie plus à un mot, elle est ignorée.
    suspend fun deleteCustomWord(id: String) {
        customWordDao.getAll().firstOrNull { it.id == id }?.let { customWordDao.delete(it) }
    }
}
