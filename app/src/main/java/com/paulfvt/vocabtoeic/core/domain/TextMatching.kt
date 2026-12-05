package com.paulfvt.vocabtoeic.core.domain

import java.text.Normalizer

// Forme comparable d'un texte saisi : sans casse, sans accents, apostrophes et tirets unifiés, espaces réduits.
// Sert à corriger les réponses écrites et à repérer les doublons quand on ajoute un mot.
fun normalizeForComparison(text: String): String {
    val withoutAccents = Normalizer.normalize(text, Normalizer.Form.NFD).replace(COMBINING_MARKS, "")
    return withoutAccents
        .lowercase()
        .replace(APOSTROPHES, "'")
        .replace(DASHES, "-")
        .replace(WHITESPACE, " ")
        .trim()
        // Un point ou un point d'exclamation final n'est pas une faute.
        .trimEnd('.', '!')
        .trim()
}

private val COMBINING_MARKS = Regex("\\p{Mn}+")
private val APOSTROPHES = Regex("[’‘`´]")
private val DASHES = Regex("[‐‑‒–—]")
private val WHITESPACE = Regex("\\s+")

enum class AnswerResult {
    CORRECT,

    // Une seule faute de frappe sur un mot assez long : compté juste, mais signalé.
    ALMOST,
    WRONG
}

object AnswerChecker {
    // En dessous, une lettre de différence change souvent le mot (« lend » / « land »).
    const val MIN_LENGTH_FOR_TYPO = 6

    fun check(answer: String, expected: String): AnswerResult {
        val given = normalizeForComparison(answer)
        val target = normalizeForComparison(expected)
        return when {
            given.isEmpty() -> AnswerResult.WRONG
            given == target -> AnswerResult.CORRECT
            target.length >= MIN_LENGTH_FOR_TYPO && editDistance(given, target) == 1 -> AnswerResult.ALMOST
            else -> AnswerResult.WRONG
        }
    }

    // Distance de Damerau-Levenshtein restreinte : insertion, suppression, remplacement ou inversion de deux lettres
    // voisines comptent chacune pour une faute (« recieve » pour « receive » = 1).
    fun editDistance(a: String, b: String): Int {
        val d = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) d[i][0] = i
        for (j in 0..b.length) d[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost)
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    d[i][j] = minOf(d[i][j], d[i - 2][j - 2] + 1)
                }
            }
        }
        return d[a.length][b.length]
    }
}

// Mot ajouté par l'utilisateur déjà présent (embarqué ou ajouté) : renvoie celui qui existe, sinon null.
fun <T> findDuplicate(english: String, existing: List<T>, englishOf: (T) -> String): T? {
    val key = normalizeForComparison(english)
    return existing.firstOrNull { normalizeForComparison(englishOf(it)) == key }
}
