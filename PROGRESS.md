# Avancement

## Grammaire (V1.1) : faite le 6 décembre 2026, à tester sur le téléphone

- 124 questions en 5 thèmes (`tools/grammar/topics/`, vérifiées par `python -I tools/grammar/validate.py`) :
  pronoms relatifs 27, temps et voix passive 24, connecteurs 24, comparatifs et quantités 25, pronoms et
  déterminants 24. Chaque thème a ses règles résumées.
- Onglet « Grammaire » : thèmes et progression, fiche du thème avec ses règles et « S'entraîner · 10 questions ».
- Séance du jour : jusqu'à 5 questions à revoir et 3 nouvelles par jour, en fin de séance.
- Correction : bonne réponse, règle, phrase traduite. Question ratée reproposée plus loin, comme un piège.
- L'onglet Bibliothèque s'appelle « Mots » dans la barre : « Bibliothèque » passait sur deux lignes avec 5 onglets.
- Vérifié sur l'émulateur : onglet, fiche du thème, entraînement complet (mauvaise et bonne réponse, fin de séance,
  10 questions vues). 74 tests JVM.
- À faire par le développeur : relire les questions (une seule bonne réponse possible), tester sur le téléphone.

## Phase 8 — Version 1.0 : préparée le 6 décembre 2026, signature et publication à faire par le développeur

Fait :
- `versionName` 1.0.0, `versionCode` 1. Signature lue dans `keystore.properties` (ignoré par Git, modèle
  `keystore.properties.example`) ; sans ce fichier, la release reste signée avec la clé de debug.
- Release minifiée par R8 (APK de 1,9 Mo) installée sur l'émulateur : séance complète du premier jour (11/11,
  streak à 1), bibliothèque, fiche, réglages, thème clair. Aucun plantage.
- README avec 6 captures (`docs/screenshots/`, émulateur, aucune donnée personnelle), installation, signature.

Reste, pour le développeur :
1. Créer la clé (commande `keytool` dans le README), la garder hors du dépôt, remplir `keystore.properties`.
2. `./gradlew assembleRelease`, renommer `app/build/outputs/apk/release/app-release.apk` en `VocabTOEIC.apk`.
3. Installer sur le téléphone et faire les tests listés plus bas (phases 4 à 7).
4. Publier : `gh release create v1.0.0 VocabTOEIC.apk --title "Vocab TOEIC 1.0.0"`.

## Phases 6 et 7 — Accueil, bibliothèque, réglages : terminées le 6 décembre 2026 (à tester sur le téléphone)

- Barre du bas : Accueil · Bibliothèque · Progrès · Réglages (4e onglet demandé par le développeur).
- Accueil : date, streak avec les jours de la semaine, séance du jour (révisions, nouveaux mots, durée) ou
  « terminée » avec l'entraînement libre, mots maîtrisés.
- Bibliothèque : thèmes avec leur progression, recherche en anglais et en français (sans accents), liste des mots
  d'un thème avec « S'entraîner sur ce thème », fiche d'un mot (exemple, famille, préposition, prochaine révision).
- Mots personnels : base v2 (table `custom_word`, migration automatique testée sur l'émulateur), ajout depuis la
  Bibliothèque ou les Réglages, doublon signalé dès la saisie avec « Voir sa fiche », mot entre accolades ajouté
  tout seul dans la phrase d'exemple, modification et suppression, liste « Mes mots ».
- Progrès : mots par état, réponses justes sur 30 jours (flashcards exclues), mots les plus ratés.
- Réglages : nouveaux mots par jour, révisions au plus, niveau, thèmes des nouveaux mots, thème clair / sombre /
  système, rappel quotidien (permission demandée à l'activation, alarme inexacte sans permission spéciale,
  reprogrammée après redémarrage), sauvegarde et restauration dans un fichier JSON choisi par l'utilisateur
  (remplacement complet, état recalculé depuis l'historique), « À propos ».
- Corrigé en testant : vocabulaire vide au premier lancement sur l'accueil (non rechargé après l'import), piège
  compté comme nouveau mot, marge du haut en double, bouton « Enregistrer » hors de l'écran, interrupteur du
  rappel trop petit, rappel jamais affiché sous Android 8 à 12 (trouvé par le lint).
- Vérifié sur l'émulateur : accueil, recherche « facture », doublon « Deadline », ajout de « stapler », rappel
  activé (alarme à 19 h vue dans `dumpsys alarm`), export puis restauration. 64 tests JVM, 1 test instrumenté.
- À tester sur le téléphone : la notification elle-même (l'émulateur n'a pas attendu 19 h), thème clair.

## Phases 4 et 5 — Séance : terminées le 6 décembre 2026 (à tester sur le téléphone)

- Données : `SessionRepository` (vocabulaire depuis Room, états, réponse enregistrée dans `review_log` puis état du
  mot recalculé depuis tout son historique, jours de séance terminée dans DataStore pour la streak), horloge
  injectée. Réglages de séance dans DataStore (`SettingsRepository`), sans écran pour l'instant.
- Écran de séance : barre de progression, croix pour quitter (les réponses déjà données restent enregistrées).
  Exercices : flashcard (retourner puis À revoir / Difficile / Bien / Facile), paires à relier (erreur = les deux
  tuiles tremblent en rouge), écriture (deux indices, correction tolérante), phrase à trou, bonne forme,
  préposition, piège avec son explication. Fin de séance : score, streak, mots passés maîtrisés.
- Accueil provisoire avec « Commencer la séance » (le vrai accueil arrive en phase 6).
- Corrigé en testant : traductions séparées (266 mots avaient « accord, contrat » en une seule chaîne, ce qui
  rendait les paires ambiguës ; le script le refuse désormais), paires sans deux mots qui partagent une traduction,
  pièges en fin de séance, thèmes dans l'ordre Bureau → Immobilier.
- Vérifié sur l'émulateur : séance complète du premier jour (flashcards puis paires, piège raté puis reproposé),
  phrase à trou, écriture avec indice et faute, réponse « Memo » acceptée pour « memo ». L'émulateur a manqué de
  mémoire une fois (ANR au démarrage à froid, pas de blocage dans le code : relancée, l'app répond).
- À tester sur le téléphone : saisie au clavier réel, tremblement et couleurs, thème clair.

## Phase 3 — Design : terminée le 6 décembre 2026 (choisi sans validation, à relire)

- Guide de style « Papier & encre » dans `design-system/index.html` : couleurs clair et sombre, règles et maquettes
  de six écrans (accueil, flashcard, paires, phrase à trou, écriture, fin de séance).
- Fond papier, encre bleu nuit pour les actions, laiton réservé à la streak, vert et rouge seulement pour la
  correction. Mots et titres en serif (Noto Serif fournie par Android, aucune police embarquée).
- Thème Compose (`core/designsystem/theme`) et premiers composants : boutons principal et secondaire, tuile de
  choix (sélectionnée, juste, fausse avec tremblement, faite) avec état lu par les lecteurs d'écran, surtitre.

## Phase 2 — Domaine : terminée le 6 décembre 2026

Kotlin pur, sans Android, 49 tests JVM (un commit par étape) :
- `review/domain` : SM-2 (variante d'Anki : 1 jour, 3 jours, puis × facilité ; « À revoir » remet à zéro), statut
  nouveau / en apprentissage (< 7 j) / en révision / maîtrisé (≥ 21 j), recalcul de l'état depuis `review_log`.
  Une seule note par mot et par jour, la plus mauvaise : un mot vu deux fois le même jour n'avance pas deux fois.
- `core/domain` : correction des réponses écrites (casse, accents, apostrophes, point final ignorés ; une faute de
  frappe tolérée à partir de 6 lettres, inversion de deux lettres comprise), recherche de doublons, streak.
- `session/domain` : exercices (phrase à trou avec mauvais choix pris dans la famille, puis les mots confondus, puis
  le thème ; bonne forme ; préposition ; piège), séance du jour (révisions dues triées par ancienneté et plafonnées,
  puis nouveaux mots par groupes de 5 en flashcards suivies de leurs paires, un nouveau piège par jour),
  entraînement libre par thème, file de séance où un mot raté revient 3 exercices plus loin (2 fois au plus).
- Choix faits sans règle écrite, à valider : les réglages de thème et de niveau ne filtrent que les nouveaux mots
  (les mots déjà vus restent révisés) ; les pièges ont leur propre répétition espacée (`trap:<id>` dans
  `review_state`) ; en révision, un mot vu 0-1 fois passe en paires ou flashcard, 2 fois en contexte, 3 fois et
  plus surtout en écriture.
- Test sur tout le vocabulaire embarqué : chaque mot donne une phrase à trou à 4 choix distincts, chaque famille un
  exercice de bonne forme, chaque préposition et chaque piège un exercice.

## Phase 1 — Vocabulaire : terminée le 6 décembre 2026

Un commit par étape (5 et 6 décembre 2026) :
- Format JSON et script `tools/vocab/validate.py` (champs, doublons, trou de la phrase d'exemple qui correspond au
  mot, famille sans 2e bonne réponse, préposition), qui produit `assets/vocab/vocab.json` et `version.txt`.
- 992 mots en 10 thèmes (de 92 à 104 mots chacun), 465 avec leur famille, 80 avec leur préposition, et 42 pièges
  (mots confondus, faux amis, since/for, despite/although…). Niveaux 1/2/3 répartis dans chaque thème.
- Base Room v1 : tables du vocabulaire (`theme`, `word`, `word_family`, `trap`, `trap_item`, remplacées à chaque
  nouvelle version) et de la progression (`review_log`, `review_state`, sans clé étrangère vers `word` pour qu'un
  import ne l'efface jamais). Import au lancement si la version du fichier a changé, en une transaction.
- Vérifié : tests JVM (lecture du fichier embarqué compris), commande de la CI verte, import affiché sur
  l'émulateur.
- À relire par le développeur quand il en a l'occasion : traductions et phrases d'exemple, rédigées sans relecture
  humaine.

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
