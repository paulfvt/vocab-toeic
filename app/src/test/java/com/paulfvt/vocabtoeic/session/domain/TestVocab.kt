package com.paulfvt.vocabtoeic.session.domain

// Petit vocabulaire de test.
object TestVocab {
    fun word(
        id: String,
        theme: String = "hr",
        level: Int = 1,
        pos: String = "noun",
        translation: String = "fr-$id",
        example: String? = "The {$id} is here.",
        family: List<String> = emptyList(),
        preposition: Preposition? = null
    ) = VocabWord(
        id = id,
        themeId = theme,
        english = id,
        partOfSpeech = pos,
        translations = listOf(translation),
        level = level,
        exampleEnglish = example,
        exampleFrench = example?.let { "fr" },
        family = family.map { FamilyMember(it, "noun") },
        preposition = preposition
    )

    val affectEffect = Trap(
        id = "affect-effect",
        kind = TrapKind.CONFUSABLE,
        explanation = "verbe / nom",
        items = listOf(
            TrapItem("affect", "influer sur", "The strike will {affect} deliveries."),
            TrapItem("effect", "effet", "It had a good {effect}.")
        )
    )
}
