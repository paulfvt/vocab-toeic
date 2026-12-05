# Vocabulaire

Source du vocabulaire embarqué dans l'app. Après toute modification :

```
python -I tools/vocab/validate.py
```

Le script vérifie les fichiers puis réécrit `app/src/main/assets/vocab/vocab.json`. Augmenter `VOCAB_VERSION` dans
le script pour que l'app réimporte les mots. Un `id` ne change jamais : la progression y est rattachée.

## `themes/<id>.json`

```json
{
  "theme": {"id": "hr", "name": "Ressources humaines et recrutement"},
  "words": [
    {
      "id": "apply",
      "en": "apply",
      "pos": "verb",
      "fr": ["postuler", "s'appliquer"],
      "level": 1,
      "example": {"en": "More than 200 people {applied} for the position.", "fr": "Plus de 200 personnes ont postulé."},
      "family": [{"en": "applicant", "pos": "noun"}, {"en": "application", "pos": "noun"}],
      "preposition": {"answer": "for", "sentence": "She applied {for} a job in sales."}
    }
  ]
}
```

- `pos` : `noun`, `verb`, `adjective`, `adverb`, `phrase`, `preposition` ou `conjunction`.
- `level` : 1 (vers 600 points), 2 (vers 750), 3 (vers 850 et plus).
- `example.en` : le trou de la phrase à trou est entre accolades, avec la forme employée dans la phrase.
- `family` (facultatif) : au moins 2 autres formes de la même racine, fausses dans la phrase d'exemple. Ce sont les
  mauvais choix de l'exercice « bonne forme ».
- `preposition` (facultatif) : phrase avec la préposition entre accolades.

## `traps.json`

Mots qu'on confond (`confusable`) et faux amis (`false-friend`) : une explication et au moins deux mots, chacun avec
sa traduction et une phrase où lui seul convient.
