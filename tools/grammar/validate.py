"""Valide les exercices de grammaire de tools/grammar/ et produit le fichier embarqué dans l'app.

Usage : python -I tools/grammar/validate.py
Entrées : topics/*.json (un fichier par thème de grammaire).
Sortie : app/src/main/assets/grammar/grammar.json, réécrit seulement si tout est valide.
"""

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent
OUTPUT = ROOT.parents[1] / "app" / "src" / "main" / "assets" / "grammar" / "grammar.json"

# Ordre des thèmes dans l'app, du plus fréquent au TOEIC au plus fin.
TOPIC_ORDER = ["relatives", "tenses", "connectors", "comparisons", "pronouns"]

ID_PATTERN = re.compile(r"^[a-z0-9]+(-[a-z0-9]+)*$")
GAP_PATTERN = re.compile(r"\{([^{}]+)\}")
MIN_CHOICES, MAX_CHOICES = 3, 4

errors: list[str] = []


def error(where: str, message: str) -> None:
    errors.append(f"{where} : {message}")


def check_text(where: str, value, field: str) -> None:
    if not isinstance(value, str) or not value.strip() or value != value.strip():
        error(where, f"« {field} » doit être un texte non vide, sans espace au début ni à la fin")


def check_keys(where: str, item: dict, allowed: set[str]) -> None:
    for key in item.keys() - allowed:
        error(where, f"champ inconnu « {key} »")
    for key in allowed - item.keys():
        error(where, f"champ manquant « {key} »")


def check_question(where: str, question: dict) -> None:
    check_keys(where, question, {"id", "level", "sentence", "choices", "rule", "fr"})
    if not isinstance(question.get("id"), str) or not ID_PATTERN.match(question["id"]):
        error(where, "« id » doit être en minuscules, chiffres et tirets")
    if question.get("level") not in (1, 2, 3):
        error(where, "« level » doit valoir 1, 2 ou 3")
    for field in ("sentence", "rule", "fr"):
        check_text(where, question.get(field), field)
    sentence = question.get("sentence")
    gaps = GAP_PATTERN.findall(sentence) if isinstance(sentence, str) else []
    if len(gaps) != 1:
        error(where, f"« sentence » doit contenir exactement un passage entre accolades (trouvé : {len(gaps)})")
    choices = question.get("choices")
    if not isinstance(choices, list) or not MIN_CHOICES <= len(choices) <= MAX_CHOICES:
        error(where, f"« choices » doit contenir de {MIN_CHOICES} à {MAX_CHOICES} réponses")
        return
    for choice in choices:
        check_text(where, choice, "choices")
    if len({c.lower() for c in choices if isinstance(c, str)}) != len(choices):
        error(where, "« choices » contient deux fois la même réponse")
    # La bonne réponse est le passage entre accolades, écrit exactement comme dans la liste.
    if len(gaps) == 1 and gaps[0] not in choices:
        error(where, f"la réponse « {gaps[0]} » n'est pas dans « choices »")


def check_rule(where: str, rule: dict) -> None:
    check_keys(where, rule, {"title", "text", "example"})
    for field in ("title", "text", "example"):
        check_text(where, rule.get(field), field)


def main() -> int:
    sys.stdout.reconfigure(encoding="utf-8")
    files = {path.stem: path for path in (ROOT / "topics").glob("*.json")}
    if sorted(files) != sorted(TOPIC_ORDER):
        error("topics", f"fichiers attendus : {TOPIC_ORDER}, trouvés : {sorted(files)}")

    topics = []
    seen_ids: set[str] = set()
    for topic_id in TOPIC_ORDER:
        path = files.get(topic_id)
        if path is None:
            continue
        data = json.loads(path.read_text(encoding="utf-8"))
        check_keys(path.name, data, {"topic", "rules", "questions"})
        topic = data.get("topic", {})
        check_keys(f"{path.name} topic", topic, {"id", "name", "summary"})
        if topic.get("id") != topic_id:
            error(path.name, f"« topic.id » doit valoir « {topic_id} » (nom du fichier)")
        check_text(path.name, topic.get("name"), "name")
        check_text(path.name, topic.get("summary"), "summary")
        if not data.get("rules"):
            error(path.name, "au moins une règle est attendue")
        for index, rule in enumerate(data.get("rules", [])):
            check_rule(f"{path.name} règle {index + 1}", rule)
        for question in data.get("questions", []):
            where = f"{path.name} {question.get('id', '?')}"
            check_question(where, question)
            if question.get("id") in seen_ids:
                error(where, "identifiant déjà utilisé")
            seen_ids.add(question.get("id"))
        topics.append(data)

    if errors:
        print(f"{len(errors)} erreur(s) :")
        for message in errors:
            print(f"- {message}")
        return 1

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps({"topics": topics}, ensure_ascii=False, separators=(",", ":"))
    OUTPUT.write_text(text + "\n", encoding="utf-8", newline="\n")
    counts = ", ".join(f"{t['topic']['id']} {len(t['questions'])}" for t in topics)
    print(f"OK : {len(seen_ids)} questions ({counts}) → {OUTPUT.relative_to(ROOT.parents[1])}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
