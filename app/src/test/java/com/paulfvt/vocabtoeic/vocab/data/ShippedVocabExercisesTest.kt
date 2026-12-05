package com.paulfvt.vocabtoeic.vocab.data

import com.paulfvt.vocabtoeic.core.domain.normalizeForComparison
import com.paulfvt.vocabtoeic.session.domain.ExerciseFactory
import com.paulfvt.vocabtoeic.session.domain.FamilyMember
import com.paulfvt.vocabtoeic.session.domain.Preposition
import com.paulfvt.vocabtoeic.session.domain.Trap
import com.paulfvt.vocabtoeic.session.domain.TrapItem
import com.paulfvt.vocabtoeic.session.domain.TrapKind
import com.paulfvt.vocabtoeic.session.domain.VocabWord
import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Fait passer tout le vocabulaire embarqué dans le générateur d'exercices : chaque mot doit donner une phrase à trou
// à 4 choix différents, avec la bonne réponse une seule fois.
class ShippedVocabExercisesTest {
    private val file = parseVocabFile(File("src/main/assets/vocab/vocab.json").readText())
    private val words = file.themes.flatMap { theme ->
        theme.words.map {
            VocabWord(
                id = it.id,
                themeId = theme.theme.id,
                english = it.en,
                partOfSpeech = it.pos,
                translations = it.fr,
                level = it.level,
                exampleEnglish = it.example.en,
                exampleFrench = it.example.fr,
                family = it.family.map { member -> FamilyMember(member.en, member.pos) },
                preposition = it.preposition?.let { p -> Preposition(p.answer, p.sentence) }
            )
        }
    }
    private val traps = file.traps.map { trap ->
        Trap(
            trap.id,
            if (trap.kind == "false-friend") TrapKind.FALSE_FRIEND else TrapKind.CONFUSABLE,
            trap.explanation,
            trap.items.map { TrapItem(it.en, it.fr, it.sentence) }
        )
    }
    private val factory = ExerciseFactory(words, traps)

    @Test
    fun `every word gives a valid gap fill`() {
        words.forEach { word ->
            val exercise = factory.gapFill(word, Random(word.id.hashCode()))
            requireNotNull(exercise) { "pas de phrase à trou pour ${word.id}" }
            assertEquals(word.id, 4, exercise.choices.map(::normalizeForComparison).toSet().size)
            assertEquals(word.id, 1, exercise.choices.count { it == exercise.sentence.answer })
        }
    }

    @Test
    fun `every word with a family gives a word form exercise`() {
        words.filter { it.family.isNotEmpty() }.forEach { word ->
            val exercise = requireNotNull(factory.wordForm(word, Random(1))) { "pas de bonne forme pour ${word.id}" }
            assertTrue(word.id, exercise.choices.size >= 3)
        }
    }

    @Test
    fun `every preposition and trap gives an exercise`() {
        words.filter { it.preposition != null }.forEach { word ->
            requireNotNull(factory.preposition(word, Random(1))) { "pas de préposition pour ${word.id}" }
        }
        traps.forEach { trap -> requireNotNull(factory.trap(trap, Random(1))) { "piège ${trap.id}" } }
    }
}
