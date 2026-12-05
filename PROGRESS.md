# Avancement

## Phase 1 — Vocabulaire : en cours (2 thèmes sur 10)

Fait le 5 décembre 2026, un commit par étape :
- Format JSON et script `tools/vocab/validate.py` (champs, doublons, trou de la phrase d'exemple qui correspond au
  mot, famille sans 2e bonne réponse, préposition), qui produit `assets/vocab/vocab.json` et `version.txt`.
- Thèmes Bureau (51 mots), RH (50 mots), Finance (98 mots), Contrats (89 mots), Marketing (92 mots), Logistique (87 mots), Voyages (84 mots), Restauration (85 mots), Santé (80 mots) et Immobilier (74 mots), 6 pièges (mots confondus et faux amis).
- Base Room v1 : tables du vocabulaire (`theme`, `word`, `word_family`, `trap`, `trap_item`, remplacées à chaque
  nouvelle version) et de la progression (`review_log`, `review_state`, sans clé étrangère vers `word` pour qu'un
  import ne l'efface jamais). Import au lancement si la version du fichier a changé, en une transaction.
- Vérifié : 2 tests JVM (lecture du fichier embarqué compris), commande de la CI verte, « 101 mots dans 2 thèmes »
  affiché sur l'émulateur.

Reste : compléter Bureau et RH (une cinquantaine de mots chacun, 790 mots aujourd'hui) et une trentaine de pièges,
pour atteindre environ 1 000 mots (décision du 5 décembre).

## Phase 0 — Squelette : terminée le 5 décembre 2026

- Projet Gradle repris de LiftApp : même catalogue de versions (réduit aux bibliothèques utiles), ktlint, CI GitHub
  Actions identique.
- App `com.paulfvt.vocabtoeic` : Hilt, Compose, Material 3, navigation à routes typées, écran d'accueil provisoire,
  thèmes clair et sombre provisoires, icône provisoire. Aucune permission.
- Dépôt public `paulfvt/vocab-toeic`, commits faits avec l'adresse « noreply » de GitHub (pas d'e-mail personnel).
- Vérifié : commande de la CI verte en local (lint : seulement des avertissements de versions plus récentes), l'app
  s'ouvre sur l'émulateur.

## Plan validé le 5 décembre 2026

Chaque phase se termine par la commande de la CI verte et, à partir de la phase 4, un test sur le téléphone.

| Phase | Contenu | Vérification |
|---|---|---|
| 0. Squelette | Projet Gradle copié de LiftApp (catalogue de versions, ktlint, CI), Compose, Hilt, navigation vide, dépôt Git | `assembleDebug` et CI verts, l'app s'ouvre sur l'émulateur |
| 1. Vocabulaire | Format JSON, script de validation dans `tools/vocab/`, 1 000 mots en 10 thèmes, import Room au lancement | Script sans erreur, test d'import, nombre de mots en base |
| 2. Domaine | SM-2, séance du jour, choix des modes, mauvais choix des QCM, comparaison des réponses écrites, streak | Tests unitaires, cas limites compris (absence de 10 jours, changement de jour à minuit, thème sans famille) |
| 3. Design | Guide de style HTML (couleurs, typo, cartes d'exercice) et maquettes des écrans de séance | Validé par le développeur |
| 4. Séance, socle | Écran de séance, flashcard, paires, écriture, fin de séance | Test sur le téléphone |
| 5. Séance, TOEIC | Phrase à trou, bonne forme, mots piégeux, préposition | Test sur le téléphone |
| 6. Accueil et bibliothèque | Accueil, streak, thèmes, fiche d'un mot, recherche, statistiques, ajout de mots personnels avec refus des doublons | Test sur le téléphone |
| 7. Réglages et rappel | Réglages, notification quotidienne, sauvegarde et restauration | Test sur le téléphone |
| 8. Version 1.0 | APK signé, README avec captures, release GitHub | Installé sur le téléphone |

Décidé le 5 décembre 2026 : nom « Vocab TOEIC », identifiant `com.paulfvt.vocabtoeic`, dépôt GitHub public.
