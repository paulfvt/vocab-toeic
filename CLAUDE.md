# App de vocabulaire TOEIC — règles du projet

App Android personnelle de révision quotidienne du vocabulaire TOEIC, hors ligne, sans compte.
Référence fonctionnelle : [docs/cahier-des-charges.md](docs/cahier-des-charges.md). Avancement : [PROGRESS.md](PROGRESS.md).
Projet frère : LiftApp (dossier voisin `../liftapp`), dont on reprend la stack, l'organisation et les règles.

Le développeur connaît Android grâce à LiftApp mais reste débutant : explique chaque choix technique non évident en
une ou deux phrases. En cas d'ambiguïté ou de point non couvert, pose la question au lieu d'inventer une règle métier.

## Stack

- Kotlin, Jetpack Compose, Material 3, Navigation Compose (routes typées), Room, DataStore, Hilt (KSP, jamais kapt).
- AGP 9 avec Kotlin intégré, versions alignées sur le catalogue de LiftApp. minSdk 26, targetSdk 36.
- Pas de permission internet. Interface en français, textes dans `strings.xml`.

## Règles non négociables

- Domaine en Kotlin pur, testé avec les cas limites (SM-2, séance du jour, mauvais choix, réponses écrites, streak).
- Migrations Room exportées et testées, `fallbackToDestructiveMigration()` interdit.
- Le vocabulaire se modifie dans `tools/vocab/` puis passe par le script de validation ; identifiants de mots stables.
- `review_log` est la source de vérité, `review_state` un cache recalculable.
- Pas de nouvelle dépendance sans l'expliquer et demander validation.
- Accessibilité : descriptions pour les lecteurs d'écran, zones tactiles de 48 dp, thèmes clair et sombre.
- Noms en anglais, commentaires en français sur les parties non évidentes, pas de code mort.
- `./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug` doit passer.

## Décisions prises avec le développeur

- (5 décembre 2026) Android natif sur le modèle de LiftApp.
- (5 décembre 2026) Nom « Vocab TOEIC », identifiant `com.paulfvt.vocabtoeic`. README : mention « projet personnel,
  non affilié à ETS » (TOEIC est une marque d'ETS).
- (5 décembre 2026) Dépôt GitHub public : aucune info personnelle dans ce qui est versionné (chemins locaux, nom
  d'utilisateur Windows, modèle de téléphone, e-mail, clés de signature). Clés et `local.properties` hors Git.
- (5 décembre 2026) Modes de la V1 : flashcards, paires à relier, écriture, phrase à trou (Part 5), bonne forme
  (familles de mots), mots piégeux et faux amis, prépositions. Audio reporté après la V1.
- (5 décembre 2026) Environ 1 000 mots (une centaine par thème) et une quarantaine de pièges.
- (5 décembre 2026) Ajout de ses propres mots dans la V1 (table à part, jamais touchée par l'import). Doublon
  refusé avec un message « déjà présent » : même mot anglais une fois normalisé (casse, espaces, accents), qu'il
  soit embarqué ou ajouté. Si une mise à jour du vocabulaire apporte un mot déjà ajouté à la main, le mot personnel
  est gardé (avec sa progression) et le mot embarqué est ignoré.
- (5 décembre 2026) Travail en boucle autonome : design choisi sans validation préalable, style épuré mais classe ;
  vérifications sur l'émulateur, tests sur le téléphone notés dans `PROGRESS.md` pour plus tard ; arrêt avant la
  signature de la release (clé et mots de passe faits par le développeur).
- (6 décembre 2026) Design « Papier & encre » validé. Règles de séance validées (rythme SM-2, réglages qui ne
  filtrent que les nouveaux mots, tolérance d'écriture, indice = Difficile, mot raté reproposé).
- (6 décembre 2026) 4e onglet « Réglages » : réglages de l'app et « Mes mots » (liste, ajout, modification des mots
  personnels), en plus de l'ajout depuis la Bibliothèque.
- (6 décembre 2026) Rubrique « Grammaire » (5e onglet) : pronoms relatifs, temps, connecteurs, comparatifs et
  quantités, pronoms et déterminants. Questions aussi ajoutées à la séance du jour, avec répétition espacée.
  Correction : règle + traduction. Contenu dans `tools/grammar/`, validé par son script ; lu depuis les assets,
  sans table Room. L'onglet Bibliothèque s'appelle « Mots » dans la barre du bas (5 onglets).
