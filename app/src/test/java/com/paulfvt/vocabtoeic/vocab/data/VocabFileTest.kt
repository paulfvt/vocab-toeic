package com.paulfvt.vocabtoeic.vocab.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VocabFileTest {
    private val sample = """
        {"version": 3, "themes": [
          {"theme": {"id": "hr", "name": "RH"}, "words": [
            {"id": "apply", "en": "apply", "pos": "verb", "fr": ["postuler", "s'appliquer"], "level": 1,
             "example": {"en": "They {applied} for it.", "fr": "Ils ont postulé."},
             "family": [{"en": "applicant", "pos": "noun"}, {"en": "application", "pos": "noun"}],
             "preposition": {"answer": "for", "sentence": "She applied {for} a job."}},
            {"id": "staff", "en": "staff", "pos": "noun", "fr": ["personnel"], "level": 2,
             "example": {"en": "The {staff} left.", "fr": "Le personnel est parti."}}
          ]}],
         "traps": [{"id": "lend-borrow", "kind": "confusable", "explanation": "…", "items": [
            {"en": "lend", "fr": "prêter", "sentence": "{lend}"}, {"en": "borrow", "fr": "emprunter", "sentence": "{borrow}"}]}]
        }
    """.trimIndent()

    @Test
    fun `maps a file to rows`() {
        val rows = parseVocabFile(sample).toRows()

        assertEquals(listOf("hr"), rows.themes.map { it.id })
        assertEquals(listOf("apply", "staff"), rows.words.map { it.id })
        val apply = rows.words.first()
        assertEquals("hr", apply.themeId)
        assertEquals(listOf("postuler", "s'appliquer"), apply.translations)
        assertEquals("for", apply.prepositionAnswer)
        assertEquals(listOf(0, 1), rows.families.map { it.position })
        assertTrue(rows.families.all { it.wordId == "apply" })
        assertNull(rows.words[1].prepositionSentence)
        assertEquals(listOf("lend", "borrow"), rows.trapItems.map { it.english })
    }

    // Le fichier réellement embarqué dans l'app doit se lire sans erreur et garder des identifiants uniques.
    @Test
    fun `shipped vocabulary file is readable`() {
        val file = parseVocabFile(File("src/main/assets/vocab/vocab.json").readText())
        val version = File("src/main/assets/vocab/version.txt").readText().trim().toInt()
        val rows = file.toRows()

        assertEquals(version, file.version)
        assertTrue(rows.words.size >= 100)
        assertEquals(rows.words.size, rows.words.map { it.id }.toSet().size)
        assertTrue(rows.words.all { word -> rows.themes.any { it.id == word.themeId } })
    }
}
