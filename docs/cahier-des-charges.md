# Cahier des charges — app de vocabulaire TOEIC : Vocab TOEIC

Version 0.1 du 5 décembre 2026, à valider par le développeur.

## 1. Objectif

Réviser chaque jour le vocabulaire du TOEIC en 10 à 15 minutes, sur Android, hors ligne, sans compte ni pub.
L'app décide quoi réviser (répétition espacée) et mélange plusieurs formes d'exercices pour qu'un mot soit reconnu,
compris en contexte et écrit sans faute.

Critère de réussite : le développeur fait sa séance du jour sans y penser (rappel, streak), et le nombre de mots
« maîtrisés » monte de semaine en semaine.

## 2. Public et contexte

- Un seul utilisateur, francophone, qui prépare le TOEIC Listening & Reading.
- Usage court et quotidien sur téléphone, souvent dans les transports : une main, pas de son en V1.
- App personnelle distribuée comme LiftApp : dépôt GitHub, APK signé dans les Releases, pas de Google Play.

## 3. Stack

Reprise de LiftApp pour réutiliser ce qui est déjà maîtrisé :
- Kotlin, Jetpack Compose, Material 3, Navigation Compose (routes typées, kotlinx.serialization).
- Room pour le vocabulaire et la progression, DataStore pour les réglages, coroutines et Flow.
- Hilt (KSP). AGP 9 avec Kotlin intégré. Versions alignées sur `gradle/libs.versions.toml` de LiftApp.
- minSdk 26, targetSdk 36. Pas de permission internet.
- CI GitHub Actions : `./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug`.

## 4. Fonctionnalités V1

### 4.1 Vocabulaire embarqué

- Environ 1 000 mots et expressions, rédigés pour l'app (pas de liste tierce, donc pas de licence à gérer).
- 10 thèmes TOEIC : bureau et communication, ressources humaines, finance et comptabilité, contrats et juridique,
  marketing et ventes, production et logistique, voyages et transports, restauration et événements,
  santé et assurances, immobilier et locaux.
- 3 niveaux indicatifs : 1 (vers 600 points), 2 (vers 750), 3 (vers 850 et plus).
- Chaque entrée : mot anglais, nature, traduction(s) française(s), phrase d'exemple professionnelle en anglais et sa
  traduction, et selon le mot : famille de mots, mots qu'on confond, préposition associée, synonymes.
- Source unique : des fichiers JSON dans `tools/vocab/`, validés par un script (champs obligatoires, doublons,
  phrase d'exemple qui contient bien le mot), puis copiés dans `assets/` et importés au lancement.

### 4.1 bis Mots personnels

- L'utilisateur peut ajouter ses propres mots : anglais, nature, traduction(s), thème, et en option une phrase
  d'exemple avec le mot entre accolades (sans phrase, le mot ne sert ni aux phrases à trou ni aux paires de contexte).
- Doublon refusé : si le mot anglais existe déjà (embarqué ou ajouté), une fois normalisé (casse, espaces, accents),
  l'app répond qu'il est déjà présent et propose d'ouvrir sa fiche.
- Les mots personnels se modifient et se suppriment ; ils sont dans une table à part, jamais touchée par l'import.

### 4.2 Répétition espacée

- Chaque mot a un état : nouveau, en apprentissage, en révision, maîtrisé (intervalle d'au moins 21 jours).
- Algorithme SM-2 (celui d'Anki, simple, testable) : intervalle, facilité, échéance.
- Les flashcards donnent une note explicite (À revoir, Difficile, Bien, Facile). Les autres exercices comptent
  comme « Bien » s'ils sont réussis du premier coup, « À revoir » sinon.
- Un mot raté revient plus tard dans la même séance.

### 4.3 Séance du jour

- Composée des révisions dues, puis de nouveaux mots (10 par jour par défaut, réglable de 0 à 30).
- Plafond de révisions par séance (100 par défaut) pour ne pas décourager après une absence.
- Un nouveau mot est d'abord présenté en flashcard, puis revu dans un autre mode pendant la même séance.
- Les modes sont mélangés selon l'état du mot : reconnaissance d'abord (paires, flashcard), puis contexte (phrase à
  trou), puis production (écriture) quand le mot est en révision.
- Possibilité de réviser un thème choisi en dehors de la séance du jour (entraînement libre, compte aussi pour la
  répétition espacée).

### 4.4 Modes d'exercice V1

1. **Flashcard** : recto anglais (ou français, sens tiré au hasard), retourner, se noter. Exemple affiché au verso.
2. **Paires à relier** : 5 mots anglais et leurs 5 traductions, en colonnes mélangées, façon Duolingo.
   Erreur : les deux cases tremblent en rouge, la paire reste à trouver.
3. **Écriture** : traduction française affichée, taper le mot anglais. Indice à la demande (première lettre puis
   lettres mélangées), qui fait compter la réponse comme « Difficile ». Comparaison sans tenir compte de la casse
   ni des espaces en trop ; une faute de frappe tolérée sur les mots de 6 lettres et plus, signalée.
4. **Phrase à trou (Part 5)** : phrase d'exemple avec le mot remplacé par un trou, 4 choix. Les mauvais choix sont
   pris en priorité dans la famille du mot (piège de forme), puis dans les mots qu'on confond, puis dans le thème.
5. **Bonne forme** : phrase à trou dont les 4 choix sont la famille du mot (employ, employee, employment,
   employable). Seulement pour les mots qui ont une famille.
6. **Mots piégeux** : choisir entre 2 ou 3 mots qu'on confond (affect / effect, rise / raise) ou entre faux amis,
   avec une explication courte après la réponse.
7. **Préposition** : compléter « comply ___ the rules ». Seulement pour les mots qui ont une préposition associée.

Après chaque réponse : correction immédiate, bonne réponse et phrase d'exemple.

### 4.4 bis Grammaire

Ajoutée le 6 décembre 2026 à la demande du développeur : exercices façon Part 5 où l'on choisit entre des mots
grammaticaux (who / whom / whose / which / that / what…).

- Cinq thèmes : pronoms relatifs, temps et voix passive, connecteurs, comparatifs et quantités, pronoms et
  déterminants. Environ 25 questions par thème, rédigées dans `tools/grammar/` et vérifiées par son script.
- Une question : une phrase à trou et 3 ou 4 choix écrits à la main, dont un seul juste. Correction : la bonne
  réponse, la règle en une phrase et la phrase traduite.
- Chaque question a sa propre répétition espacée (identifiant `grammar:<id>` dans `review_log`).
- Séance du jour : après les pièges, les questions de grammaire à revoir (5 au plus) et 3 nouvelles par jour, prises
  à tour de rôle dans chaque thème. Pas de nouvelle question si les nouveaux mots sont à 0 ; le niveau maximum
  s'applique aussi. Les questions ne comptent pas dans les « nouveaux mots » annoncés sur l'accueil.
- Onglet « Grammaire » : les thèmes avec leur progression ; pour chaque thème, les règles résumées et un
  entraînement de 10 questions (les plus fragiles d'abord, puis des nouvelles), qui ne compte pas pour la streak.

### 4.5 Motivation

- Objectif du jour : finir la séance du jour. Streak en jours, une journée sans séance la casse.
- Accueil : streak, séance du jour (mots à revoir, nouveaux mots, durée estimée), bouton « Commencer ».
- Fin de séance : nombre de réponses justes, mots passés « maîtrisés », streak.
- Rappel quotidien par notification à l'heure choisie, seulement si la séance n'est pas faite.
  Permission demandée quand on active le rappel, jamais au lancement.

### 4.6 Bibliothèque et statistiques

Barre du bas : Accueil · Mots (la Bibliothèque) · Grammaire · Progrès · Réglages.

- Liste des thèmes avec leur progression, liste des mots d'un thème, recherche FR et EN.
- Fiche d'un mot : traductions, exemple, famille, pièges, préposition, état et prochaine révision.
- Statistiques : mots par état, réponses justes sur 30 jours, mots les plus ratés.

### 4.7 Réglages

- Nouveaux mots par jour, plafond de révisions, thèmes inclus dans la séance du jour, niveau maximum.
- Rappel (activé, heure). Thème clair, sombre ou système.
- Sauvegarde et restauration de la progression dans un fichier (sans les mots, qui sont embarqués).

## 5. Hors V1 (versions suivantes)

- Audio : dictée et « écoute et choisis » avec la synthèse vocale d'Android (hors ligne).
- Synonymes et paraphrases (Part 7), collocations au-delà des prépositions.
- Widget « mot du jour », simulation chronométrée de Part 5.

## 6. Architecture

Comme LiftApp :
- UI : écrans Compose sans logique, un ViewModel par écran qui expose un `StateFlow`.
- Domaine en Kotlin pur, testé : SM-2, composition de la séance, génération des exercices et des mauvais choix,
  comparaison des réponses écrites, streak.
- Données : Room (tables `word`, `word_family`, `confusable`, `review_state`, `review_log`), repositories.
- Packages par fonctionnalité : `home`, `session`, `library`, `stats`, `settings`, plus `core` et `navigation`.

## 7. Règles de données

- Horodatages en UTC, jour de la séance et streak dans le fuseau du téléphone.
- `review_log` est la source de vérité (chaque réponse) ; `review_state` est un cache recalculable.
- Mettre à jour le vocabulaire ne doit jamais effacer la progression : les mots ont un identifiant stable.
- Migrations Room écrites et testées, jamais de migration destructive.

## 8. Phases

Voir `PROGRESS.md`.
