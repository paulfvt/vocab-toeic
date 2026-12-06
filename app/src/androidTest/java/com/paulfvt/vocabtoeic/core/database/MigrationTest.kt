package com.paulfvt.vocabtoeic.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), VocabDatabase::class.java)

    // La progression enregistrée en version 1 doit survivre au passage en version 2.
    @Test
    fun migrate1To2KeepsProgressAndAddsCustomWords() {
        helper.createDatabase(DB, 1).use { db ->
            db.execSQL(
                "INSERT INTO review_log (wordId, exercise, answeredAt, rating) VALUES ('apply', 'flashcard', 1, 2)"
            )
            db.execSQL(
                "INSERT INTO review_state (wordId, repetitions, intervalDays, easeFactor, dueEpochDay, lapses) " +
                    "VALUES ('apply', 1, 1, 2.5, 100, 0)"
            )
        }
        helper.runMigrationsAndValidate(DB, 2, true).use { db ->
            db.query("SELECT COUNT(*) FROM review_log").use {
                it.moveToFirst()
                assertEquals(1, it.getInt(0))
            }
            db.query("SELECT dueEpochDay FROM review_state").use {
                it.moveToFirst()
                assertEquals(100, it.getInt(0))
            }
            db.execSQL(
                "INSERT INTO custom_word VALUES ('custom-1', 'office', 'stapler', 'noun', '[\"agrafeuse\"]', NULL, NULL, 5)"
            )
            db.query("SELECT english FROM custom_word").use {
                it.moveToFirst()
                assertEquals("stapler", it.getString(0))
            }
        }
    }

    private companion object {
        const val DB = "migration-test"
    }
}
