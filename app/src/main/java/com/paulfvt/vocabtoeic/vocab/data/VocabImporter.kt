package com.paulfvt.vocabtoeic.vocab.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.room.withTransaction
import com.paulfvt.vocabtoeic.core.database.VocabDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

// Importe le vocabulaire embarqué au premier lancement, puis à chaque nouvelle version du fichier.
// Le vocabulaire est remplacé en entier ; la progression est rattachée aux identifiants de mots et n'est pas touchée.
@Singleton
class VocabImporter @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val database: VocabDatabase,
    private val preferences: DataStore<Preferences>
) {
    suspend fun importIfNeeded() = withContext(Dispatchers.IO) {
        val assetVersion = context.assets.open(VERSION_ASSET).bufferedReader().use { it.readText().trim().toInt() }
        val importedVersion = preferences.data.first()[IMPORTED_VERSION_KEY] ?: 0
        if (assetVersion <= importedVersion) return@withContext

        val file = context.assets.open(VOCAB_ASSET).bufferedReader().use { parseVocabFile(it.readText()) }
        val rows = file.toRows()
        val dao = database.vocabDao()
        // Une seule transaction : si l'import échoue au milieu, rien n'est écrit et il sera retenté au prochain
        // lancement.
        database.withTransaction {
            dao.deleteTrapItems()
            dao.deleteTraps()
            dao.deleteWordFamilies()
            dao.deleteWords()
            dao.deleteThemes()
            dao.insertThemes(rows.themes)
            dao.insertWords(rows.words)
            dao.insertWordFamilies(rows.families)
            dao.insertTraps(rows.traps)
            dao.insertTrapItems(rows.trapItems)
        }
        preferences.edit { it[IMPORTED_VERSION_KEY] = file.version }
        Log.i(TAG, "Vocabulaire v${file.version} importé : ${rows.words.size} mots")
    }

    private companion object {
        const val TAG = "VocabImporter"
        const val VOCAB_ASSET = "vocab/vocab.json"
        const val VERSION_ASSET = "vocab/version.txt"
        val IMPORTED_VERSION_KEY = intPreferencesKey("imported_vocab_version")
    }
}
