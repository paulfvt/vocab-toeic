package com.paulfvt.vocabtoeic.settings.backup

import com.paulfvt.vocabtoeic.settings.data.AppSettings
import com.paulfvt.vocabtoeic.settings.data.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupFileTest {
    private val file = BackupFile(
        exportedAt = 1_000,
        answers = listOf(BackupAnswer("apply", "writing", 500, 2)),
        customWords = listOf(
            BackupCustomWord("custom-1", "office", "stapler", "noun", listOf("agrafeuse"), null, null, 10)
        ),
        completedDays = listOf(20_000, 20_001),
        settings = AppSettings(newWordsPerDay = 15, themeIds = setOf("hr"), themeMode = ThemeMode.DARK)
    )

    @Test
    fun `a backup survives encoding and decoding`() {
        assertEquals(file, BackupFile.decode(BackupFile.encode(file)))
    }

    @Test
    fun `unknown fields from a later minor change are ignored`() {
        val text = BackupFile.encode(file).replaceFirst("{", "{\"extra\":1,")
        assertEquals(file, BackupFile.decode(text))
    }

    @Test
    fun `other files and newer formats are refused`() {
        assertNull(BackupFile.decode("not json"))
        assertNull(BackupFile.decode("{\"hello\": 1}"))
        assertNull(BackupFile.decode(BackupFile.encode(file.copy(format = BackupFile.FORMAT + 1))))
    }
}
