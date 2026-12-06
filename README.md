<h1 align="center">Vocab TOEIC</h1>

<p align="center">
  <strong>Le vocabulaire du TOEIC, dix minutes par jour.</strong><br>
  Flashcards, paires à relier, phrases à trou façon Part 5 : l'app choisit quoi réviser, tu gardes le rythme.
</p>

<p align="center">
  <a href="https://github.com/paulfvt/vocab-toeic/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/paulfvt/vocab-toeic/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Android 8.0 et plus" src="https://img.shields.io/badge/Android-8.0%2B-3ddc84">
  <a href="LICENSE"><img alt="Licence MIT" src="https://img.shields.io/badge/licence-MIT-blue"></a>
</p>

---

Vocab TOEIC est une app Android gratuite pour réviser chaque jour le vocabulaire du TOEIC. Pas de compte, pas de pub,
pas d'internet : tout reste sur le téléphone. Une répétition espacée (comme Anki) décide quels mots revoir, et les
exercices changent à mesure que tu connais un mot : le reconnaître, le comprendre dans une phrase, puis l'écrire.

## Aperçu

<p align="center">
  <img src="docs/screenshots/accueil.webp" alt="Accueil : streak de la semaine et séance du jour" width="240">
  <img src="docs/screenshots/flashcard.webp" alt="Flashcard retournée avec la traduction et un exemple" width="240">
  <img src="docs/screenshots/paires.webp" alt="Paires à relier entre l'anglais et le français" width="240">
</p>
<p align="center">
  <img src="docs/screenshots/piege.webp" alt="Mot piégeux affect / effect avec son explication" width="240">
  <img src="docs/screenshots/bibliotheque.webp" alt="Bibliothèque : les dix thèmes et leur progression" width="240">
  <img src="docs/screenshots/fiche-mot.webp" alt="Fiche d'un mot avec son exemple et sa prochaine révision" width="240">
</p>

## Fonctionnalités

**La séance du jour**
- Les mots à revoir aujourd'hui, puis 10 nouveaux mots (réglable de 0 à 30), présentés par groupes de 5 et aussitôt
  revus en paires à relier.
- Répétition espacée : un mot réussi revient de plus en plus tard, un mot raté repart de zéro et revient plus loin
  dans la même séance.
- Fin de séance : score, mots maîtrisés et streak.

**Sept exercices**
- Flashcard, avec ta propre note (À revoir, Difficile, Bien, Facile).
- Paires à relier.
- Écriture du mot anglais, avec indices et une faute de frappe tolérée sur les mots longs.
- Phrase à trou façon Part 5 : les mauvais choix viennent de la famille du mot (employ, employee, employment…).
- Bonne forme du mot, préposition (comply *with*), mots piégeux et faux amis (affect / effect, actually…).

**La grammaire**
- 124 questions façon Part 5 en 5 thèmes : pronoms relatifs (who / whom / whose / which…), temps et voix passive,
  connecteurs (although / despite…), comparatifs et quantités, pronoms et déterminants.
- Après chaque réponse, la règle en une phrase et la traduction. Les règles de chaque thème sont résumées dans
  l'onglet Grammaire.
- Quelques questions chaque jour dans la séance, avec la même répétition espacée que les mots, et un entraînement
  libre par thème.

**Le vocabulaire**
- 992 mots et expressions en 10 thèmes : bureau, RH, finance, marketing, logistique, voyages, restauration,
  contrats, santé, immobilier. Trois niveaux (vers 600, 750 et 850 points) et 42 pièges.
- Tes propres mots : ajout, modification, suppression. Un mot déjà présent est signalé dès la saisie.
- Recherche en anglais et en français, fiche de chaque mot, entraînement libre sur un thème.

**Le reste**
- Streak, statistiques (mots maîtrisés, réponses justes sur 30 jours, mots les plus ratés).
- Rappel quotidien, seulement si la séance n'est pas faite.
- Thème clair ou sombre, sauvegarde et restauration de ta progression dans un fichier.

## Installer

Une fois la première version publiée, l'APK sera dans les
[Releases](https://github.com/paulfvt/vocab-toeic/releases). Android demande d'autoriser l'installation
d'applications inconnues pour le navigateur ou le gestionnaire de fichiers utilisé.

## Développer

Kotlin, Jetpack Compose, Material 3, Room, DataStore, Hilt. Les règles du projet sont dans [CLAUDE.md](CLAUDE.md),
les fonctionnalités dans le [cahier des charges](docs/cahier-des-charges.md) et l'avancement dans
[PROGRESS.md](PROGRESS.md).

```
./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug
```

Le vocabulaire se modifie dans [tools/vocab](tools/vocab/README.md) et la grammaire dans
[tools/grammar](tools/grammar/README.md), puis passent par leur script de validation.

**Signer une version** : copier `keystore.properties.example` en `keystore.properties` (ignoré par Git) et le
remplir. Sans ce fichier, la release est signée avec la clé de debug, pour les tests seulement. Pour créer la clé :

```
keytool -genkeypair -v -keystore ../keys/vocab-toeic.jks -alias vocab-toeic -keyalg RSA -keysize 4096 -validity 10000
```

Garder la clé et ses mots de passe hors du dépôt et en lieu sûr : sans elle, une mise à jour ne s'installe plus
par-dessus la version précédente.

## Licence

Code sous licence [MIT](LICENSE). Vocabulaire rédigé pour l'app. Icônes Material Icons (Apache 2.0).

Projet personnel, non affilié à ETS. TOEIC est une marque déposée d'ETS.
