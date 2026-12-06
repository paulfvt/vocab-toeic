package com.paulfvt.vocabtoeic.grammar.data

import android.content.Context
import com.paulfvt.vocabtoeic.grammar.domain.GrammarTopic
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

// Exercices de grammaire lus directement dans le fichier embarqué, sans passer par Room : c'est un contenu figé qu'on
// ne filtre ni ne modifie jamais. La progression, elle, est dans review_log comme pour les mots (« grammar:<id> »).
@Singleton
class GrammarRepository @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val mutex = Mutex()
    private var cache: List<GrammarTopic>? = null

    suspend fun topics(): List<GrammarTopic> = mutex.withLock {
        cache ?: withContext(Dispatchers.IO) {
            context.assets.open(ASSET).bufferedReader().use { parseGrammarFile(it.readText()) }
        }.also { cache = it }
    }

    private companion object {
        const val ASSET = "grammar/grammar.json"
    }
}
