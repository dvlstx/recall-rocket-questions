#!/usr/bin/env python3
"""Checks the question feed before it is pushed.

Usage:  python3 tools/validate.py          (run from the question-feed folder)

Mirrors the rules the Recall Rocket app uses when it loads a pack, and also
warns about repeated answers so the weekly packs stay fresh.
"""
import json, os, re, sys, unicodedata

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CATS = {"sci", "ss", "la", "ah", "math"}
SUBJECTS = {"math", "sci", "ss", "ela", "geo"}
errors, warnings = [], []

def norm(s):
    s = unicodedata.normalize("NFD", s.lower())
    s = "".join(ch for ch in s if not unicodedata.combining(ch))
    s = re.sub(r"^(the|a|an)\s+", "", s.lstrip("="))
    return re.sub(r"[^a-z0-9]+", "", s)

def load(path):
    try:
        with open(path, encoding="utf-8") as f:
            return json.load(f)
    except Exception as e:
        errors.append(f"{os.path.relpath(path, ROOT)}: not valid JSON ({e})")
        return None

builtin = load(os.path.join(ROOT, "tools", "builtin-answers.json")) or {"qr": {}}
seen = {}   # normalized answer -> where it was used
for cat, answers in builtin.get("qr", {}).items():
    for a in answers:
        seen.setdefault((cat, norm(a)), "built into the app")

index = load(os.path.join(ROOT, "feed", "index.json"))
if index is None:
    sys.exit("feed/index.json is missing or broken")
ids = set()
texts = set()
total = 0
for ref in index.get("packs", []):
    pid, url = ref.get("id", ""), ref.get("url", "")
    if not pid or not url:
        errors.append(f"index entry missing id or url: {ref}"); continue
    if pid in ids:
        errors.append(f"pack id {pid} is listed twice"); continue
    ids.add(pid)
    path = os.path.join(ROOT, "feed", url)
    if not os.path.exists(path):
        errors.append(f"{pid}: file {url} not found"); continue
    pack = load(path)
    if pack is None:
        continue
    if pack.get("id") != pid:
        errors.append(f"{url}: id inside the file ({pack.get('id')}) doesn't match the index ({pid})")
    qr = pack.get("qr", [])
    if ref.get("count") not in (None, len(qr)):
        warnings.append(f"{pid}: index count {ref.get('count')} but pack has {len(qr)} toss-ups")
    for n, q in enumerate(qr, 1):
        where = f"{pid} #{n}"
        cat, text, ans = q.get("cat", ""), q.get("text", ""), q.get("ans", "")
        if cat not in CATS: errors.append(f"{where}: unknown category '{cat}' (use {sorted(CATS)})")
        if not (20 <= len(text) <= 900): errors.append(f"{where}: text must be 20-900 characters (has {len(text)})")
        if not ans.strip(): errors.append(f"{where}: missing answer")
        if not isinstance(q.get("accept", []), list): errors.append(f"{where}: accept must be a list")
        for a in q.get("accept", []):
            if not norm(a): errors.append(f"{where}: accepted answer '{a}' has no letters or digits")
        key = (cat, norm(ans))
        if key in seen: warnings.append(f"{where}: answer '{ans.lstrip('=')}' was already used ({seen[key]})")
        else: seen[key] = pid
        t = norm(text)
        if t in texts: errors.append(f"{where}: exact duplicate question text")
        texts.add(t)
        total += 1
    for deck in pack.get("decks", []):
        where = f"{pid} deck {deck.get('id')}"
        if deck.get("subject") not in SUBJECTS: errors.append(f"{where}: subject must be one of {sorted(SUBJECTS)}")
        lines = [l for l in deck.get("items", "").split("\n") if l.strip()]
        if len(lines) < 2: errors.append(f"{where}: needs at least 2 cards")
        for l in lines:
            if not re.search(r"\s\|\s", l): errors.append(f"{where}: line without ' | ' separator: {l[:60]}")

for w in warnings: print("warning:", w)
for e in errors: print("ERROR:", e)
print(f"{len(ids)} pack(s), {total} toss-ups, {len(errors)} error(s), {len(warnings)} warning(s)")
sys.exit(1 if errors else 0)
