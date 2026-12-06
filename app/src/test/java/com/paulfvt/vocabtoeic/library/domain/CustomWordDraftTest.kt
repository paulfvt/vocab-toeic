package com.paulfvt.vocabtoeic.library.domain

import com.paulfvt.vocabtoeic.session.domain.VocabWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomWordDraftTest {
    private fun word(id: String, english: String) =
        VocabWord(id, "office", english, "noun", listOf("fr"), 1, null, null)

    private val existing = listOf(word("resume", "résumé"), word("custom-1", "stapler"))
    private val draft =
        CustomWordDraft(english = "  Spreadsheet  ", translations = "tableur, feuille de calcul,", themeId = "office")

    @Test
    fun `valid draft is cleaned`() {
        val result = checkDraft(draft, existing) as DraftCheck.Valid
        assertEquals("Spreadsheet", result.english)
        assertEquals(listOf("tableur", "feuille de calcul"), result.translations)
        assertNull(result.exampleWithGap)
    }

    @Test
    fun `duplicate of a built-in word is refused whatever the accents and case`() {
        val result = checkDraft(draft.copy(english = "RESUME"), existing)
        assertEquals(DraftCheck.Duplicate(existing[0]), result)
    }

    @Test
    fun `duplicate of a custom word is refused, except the word being edited`() {
        assertTrue(checkDraft(draft.copy(english = "stapler"), existing) is DraftCheck.Duplicate)
        assertTrue(checkDraft(draft.copy(english = "stapler"), existing, editingId = "custom-1") is DraftCheck.Valid)
    }

    @Test
    fun `missing fields are reported in order`() {
        assertEquals(DraftCheck.MissingEnglish, checkDraft(draft.copy(english = " "), existing))
        assertEquals(DraftCheck.MissingTranslation, checkDraft(draft.copy(translations = " , "), existing))
        assertEquals(DraftCheck.MissingTheme, checkDraft(draft.copy(themeId = ""), existing))
    }

    @Test
    fun `example gets the word between braces, inflected form included`() {
        val result = checkDraft(
            draft.copy(example = "I updated the spreadsheets yesterday."),
            existing
        ) as DraftCheck.Valid
        assertEquals("I updated the {spreadsheets} yesterday.", result.exampleWithGap)
        assertEquals("The {schedule} changed.", markWord("The schedule changed.", "Schedule"))
    }

    @Test
    fun `example without the word is refused`() {
        assertEquals(DraftCheck.ExampleWithoutWord, checkDraft(draft.copy(example = "Nothing here."), existing))
    }
}
