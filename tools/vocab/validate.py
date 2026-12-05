"""Valide le vocabulaire de tools/vocab/ et produit le fichier embarqué dans l'app.

Usage : python -I tools/vocab/validate.py
Entrées : themes/*.json (un fichier par thème) et traps.json (mots piégeux et faux amis).
Sorties : app/src/main/assets/vocab/vocab.json et version.txt, réécrits seulement si tout est valide.
"""

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent
OUTPUT = ROOT.parents[1] / "app" / "src" / "main" / "assets" / "vocab" / "vocab.json"

# Augmenter à chaque modification du vocabulaire : l'app réimporte les mots quand ce numéro change.
VOCAB_VERSION = 13

# Ordre des thèmes dans l'app : les nouveaux mots arrivent dans cet ordre, du quotidien du bureau au plus technique.
THEME_ORDER = ["office", "hr", "finance", "marketing", "logistics", "travel", "dining", "contracts", "health", "property"]

POS = {"noun", "verb", "adjective", "adverb", "phrase", "preposition", "conjunction"}
ID_PATTERN = re.compile(r"^[a-z0-9]+(-[a-z0-9]+)*$")
# Le trou de la phrase d'exemple : exactement un passage entre accolades, la forme du mot telle qu'elle est employée.
GAP_PATTERN = re.compile(r"\{([^{}]+)\}")

errors: list[str] = []


def error(where: str, message: str) -> None:
    errors.append(f"{where} : {message}")


def check_text(where: str, value, field: str) -> None:
    if not isinstance(value, str) or not value.strip() or value != value.strip():
        error(where, f"« {field} » doit être un texte non vide, sans espace au début ni à la fin")


def check_gap_sentence(where: str, sentence, field: str) -> str | None:
    """Vérifie une phrase à trou et renvoie la forme entre accolades."""
    check_text(where, sentence, field)
    if not isinstance(sentence, str):
        return None
    gaps = GAP_PATTERN.findall(sentence)
    if len(gaps) != 1:
        error(where, f"« {field} » doit contenir exactement un passage entre accolades (trouvé : {len(gaps)})")
        return None
    return gaps[0]


def check_word(where: str, word: dict) -> None:
    allowed = {"id", "en", "pos", "fr", "level", "example", "family", "preposition"}
    for key in word.keys() - allowed:
        error(where, f"champ inconnu « {key} »")
    if not isinstance(word.get("id"), str) or not ID_PATTERN.match(word["id"]):
        error(where, "« id » doit être en minuscules, chiffres et tirets (ex. « comply-with »)")
    check_text(where, word.get("en"), "en")
    if word.get("pos") not in POS:
        error(where, f"« pos » doit valoir l'un de {sorted(POS)}")
    fr = word.get("fr")
    if not isinstance(fr, list) or not fr:
        error(where, "« fr » doit être une liste d'au moins une traduction")
    else:
        for translation in fr:
            check_text(where, translation, "fr")
            # Une traduction par élément : « accord, contrat » doit être ["accord", "contrat"], sinon les paires
            # à relier affichent les deux et deviennent ambiguës.
            if isinstance(translation, str) and "," in re.sub(r"\([^)]*\)", "", translation):
                error(where, f"« {translation} » : une traduction par élément de « fr », sans virgule")
    if word.get("level") not in (1, 2, 3):
        error(where, "« level » doit valoir 1, 2 ou 3")

    example = word.get("example")
    if not isinstance(example, dict) or example.keys() != {"en", "fr"}:
        error(where, "« example » doit avoir exactement « en » et « fr »")
    else:
        gap = check_gap_sentence(where, example["en"], "example.en")
        check_text(where, example["fr"], "example.fr")
        # La forme du trou doit être le mot lui-même ou une forme fléchie qui en garde le début
        # (schedule → scheduled), sinon la phrase ne teste pas ce mot.
        if gap is not None and isinstance(word.get("en"), str):
            stem = word["en"].lower()[: max(3, len(word["en"]) - 2)]
            if word["en"].lower() not in gap.lower() and not gap.lower().startswith(stem):
                error(where, f"le trou « {gap} » ne correspond pas au mot « {word['en']} »")

    family = word.get("family")
    if family is not None:
        # Famille de mots : formes de la même racine (employ, employee, employment), servent de mauvais choix
        # dans l'exercice « bonne forme ». Au moins 2 autres formes pour proposer 3 choix ou plus.
        if not isinstance(family, list) or len(family) < 2:
            error(where, "« family » doit lister au moins 2 autres formes")
        else:
            for member in family:
                if not isinstance(member, dict) or member.keys() != {"en", "pos"}:
                    error(where, "chaque forme de « family » a exactement « en » et « pos »")
                    continue
                check_text(where, member["en"], "family.en")
                if member["pos"] not in POS:
                    error(where, f"forme « {member['en']} » : « pos » inconnu")
            forms = [m.get("en", "").lower() for m in family if isinstance(m, dict)]
            if len(set(forms)) != len(forms):
                error(where, "« family » contient deux fois la même forme")
            if isinstance(example, dict) and isinstance(example.get("en"), str):
                gaps = GAP_PATTERN.findall(example["en"])
                if gaps and gaps[0].lower() in forms:
                    error(where, "la forme du trou ne doit pas figurer dans « family » (ce serait une 2e bonne réponse)")

    prep = word.get("preposition")
    if prep is not None:
        # Préposition associée : la phrase met la préposition entre accolades (« comply {with} the rules »).
        if not isinstance(prep, dict) or prep.keys() != {"answer", "sentence"}:
            error(where, "« preposition » doit avoir exactement « answer » et « sentence »")
        else:
            gap = check_gap_sentence(where, prep["sentence"], "preposition.sentence")
            if gap is not None and gap != prep["answer"]:
                error(where, "le trou de « preposition.sentence » doit être « answer »")


def check_trap(where: str, trap: dict) -> None:
    if trap.keys() != {"id", "kind", "explanation", "items"}:
        error(where, "un piège a exactement « id », « kind », « explanation » et « items »")
        return
    if not ID_PATTERN.match(str(trap["id"])):
        error(where, "« id » invalide")
    if trap["kind"] not in {"confusable", "false-friend"}:
        error(where, "« kind » doit valoir « confusable » ou « false-friend »")
    check_text(where, trap["explanation"], "explanation")
    items = trap["items"]
    if not isinstance(items, list) or len(items) < 2:
        error(where, "« items » doit avoir au moins 2 éléments (le mot et ce avec quoi on le confond)")
        return
    for item in items:
        if not isinstance(item, dict) or item.keys() != {"en", "fr", "sentence"}:
            error(where, "chaque élément de « items » a exactement « en », « fr » et « sentence »")
            continue
        check_text(where, item["en"], "items.en")
        check_text(where, item["fr"], "items.fr")
        gap = check_gap_sentence(where, item["sentence"], "items.sentence")
        if gap is not None and gap.lower() != item["en"].lower():
            error(where, f"le trou de la phrase de « {item['en']} » doit être ce mot")
    names = [i.get("en", "").lower() for i in items if isinstance(i, dict)]
    if len(set(names)) != len(names):
        error(where, "« items » contient deux fois le même mot")


def main() -> int:
    # La console Windows n'est pas en UTF-8 par défaut : sans ça, les accents s'affichent mal.
    sys.stdout.reconfigure(encoding="utf-8")
    sys.stderr.reconfigure(encoding="utf-8")
    themes = []
    seen_ids: dict[str, str] = {}
    seen_words: dict[tuple[str, str], str] = {}
    paths = sorted((ROOT / "themes").glob("*.json"), key=lambda p: THEME_ORDER.index(p.stem) if p.stem in THEME_ORDER else 99)
    for path in paths:
        data = json.loads(path.read_text(encoding="utf-8"))
        theme = data.get("theme", {})
        if theme.keys() != {"id", "name"} or not ID_PATTERN.match(str(theme.get("id"))):
            error(path.name, "« theme » doit avoir « id » (minuscules et tirets) et « name »")
            continue
        for index, word in enumerate(data.get("words", [])):
            where = f"{path.name} #{index + 1} ({word.get('en', '?')})"
            check_word(where, word)
            word_id = word.get("id")
            if word_id in seen_ids:
                error(where, f"id « {word_id} » déjà utilisé dans {seen_ids[word_id]}")
            seen_ids[word_id] = path.name
            key = (str(word.get("en")).lower(), str(word.get("pos")))
            if key in seen_words:
                error(where, f"mot déjà présent dans {seen_words[key]}")
            seen_words[key] = path.name
        themes.append(data)

    traps_path = ROOT / "traps.json"
    traps = json.loads(traps_path.read_text(encoding="utf-8")) if traps_path.exists() else []
    trap_ids = set()
    for index, trap in enumerate(traps):
        where = f"traps.json #{index + 1}"
        check_trap(where, trap)
        if trap.get("id") in trap_ids:
            error(where, f"id « {trap.get('id')} » déjà utilisé")
        trap_ids.add(trap.get("id"))

    if errors:
        print(f"{len(errors)} erreur(s) :", file=sys.stderr)
        for line in errors:
            print(f"  - {line}", file=sys.stderr)
        return 1

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    payload = {"version": VOCAB_VERSION, "themes": themes, "traps": traps}
    OUTPUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8", newline="\n")
    # version.txt évite à l'app de relire tout le vocabulaire à chaque lancement pour savoir s'il a changé.
    (OUTPUT.parent / "version.txt").write_text(f"{VOCAB_VERSION}\n", encoding="utf-8", newline="\n")
    words = sum(len(t["words"]) for t in themes)
    with_family = sum(1 for t in themes for w in t["words"] if "family" in w)
    with_prep = sum(1 for t in themes for w in t["words"] if "preposition" in w)
    print(f"OK : {len(themes)} thèmes, {words} mots ({with_family} avec famille, {with_prep} avec préposition), "
          f"{len(traps)} pièges.")
    for t in themes:
        levels = [w["level"] for w in t["words"]]
        print(f"  {t['theme']['id']:<12} {len(levels):>3} mots  niveaux 1/2/3 : "
              f"{levels.count(1)}/{levels.count(2)}/{levels.count(3)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
