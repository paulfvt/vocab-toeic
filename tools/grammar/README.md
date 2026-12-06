# Grammaire

Source des exercices de grammaire embarqués dans l'app. Après toute modification :

```
python -I tools/grammar/validate.py
```

Le script vérifie les fichiers puis réécrit `app/src/main/assets/grammar/grammar.json`. L'app lit ce fichier à chaque
lancement : pas de numéro de version à augmenter. Un `id` de question ne change jamais : la progression y est
rattachée.

## `topics/<id>.json`

```json
{
  "topic": {"id": "relatives", "name": "Pronoms relatifs", "summary": "who, whom, whose, which, that, what"},
  "rules": [
    {"title": "whose", "text": "Dont, avec une idée de possession : toujours suivi d'un nom.", "example": "The firm whose logo you like is Swiss."}
  ],
  "questions": [
    {
      "id": "rel-whose-manager",
      "level": 1,
      "sentence": "The manager {whose} office is next to mine is on leave this week.",
      "choices": ["who", "whom", "whose", "which"],
      "rule": "Dont + possession (son bureau), suivi d'un nom : whose.",
      "fr": "Le responsable dont le bureau est à côté du mien est en congé cette semaine."
    }
  ]
}
```

- `sentence` : la bonne réponse entre accolades, écrite exactement comme dans `choices`.
- `choices` : 3 ou 4 réponses. Une seule doit être juste : éviter par exemple `that` et `which` ensemble dans une
  relative sans virgule, où les deux sont corrects.
- `level` : 1 (vers 600 points), 2 (vers 750), 3 (vers 850 et plus).
