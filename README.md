# Recall Rocket question feed

This folder is the "weekly questions" source for the Recall Rocket app. It lives in its own **public** GitHub repository. The app checks it about once a day and quietly adds any new packs it finds. Nothing in the app needs rebuilding when questions are added.

```
index.html, sw.js,        the website version of the app (dvlstx.github.io/recall-rocket-questions)
manifest.webmanifest,     — don't edit these when adding packs
icons/
feed/
  index.json              list of packs (the app reads this first)
  packs/2026-12-11.json   one file per week
tools/
  check.sh                runs both checks below
  validate.py             format rules and repeated answers
  checker/                the app's answer checker, to test every toss-up the way the app grades it
  builtin-answers.json    answers already inside the app (so packs don't repeat them)
WRITING.md                what each weekly pack should contain
```

## The website

This repository is also published as a website at **https://dvlstx.github.io/recall-rocket-questions/** (GitHub Pages, from the `main` branch). It's the web version of Recall Rocket for devices that can't install the Android app, such as a Family Link Chromebook. It reads the same `feed/` packs, keeps them on the device, and works offline after the first visit. The page files are built from the web app's source, so change the app there rather than editing `index.html` by hand.

## Where it lives

This feed is published at **github.com/dvlstx/recall-rocket-questions** (public, so the app can download it without signing in). The app is built with this address already in `AppConfig.java`:
`https://raw.githubusercontent.com/dvlstx/recall-rocket-questions/main/feed/index.json`

It can also be changed in the app under **Settings › Weekly new questions**.

## Adding a pack

1. Create `feed/packs/YYYY-MM-DD.json` (format below).
2. Add it to the end of `packs` in `feed/index.json`.
3. Run `bash tools/check.sh` and fix any errors. It runs `tools/validate.py` (format and repeats), then the Android app's answer checker (`tools/checker`, a copy of the app's `core` code) and the website's answer checker (`tools/webcheck.js`) on every toss-up.
4. Commit and push. Phones pick it up within a day, or right away with **Save and check now**.

Never rename or reorder a pack that has already been published: the app remembers packs by id, and toss-ups by their position in the pack. To fix a mistake, publish a new pack with the corrected question.

### index.json

```json
{"version": 1, "packs": [
  {"id": "2026-12-11", "url": "packs/2026-12-11.json", "count": 39, "title": "First pack: December 2026"}
]}
```

### A pack

```json
{
  "id": "2026-12-18",
  "title": "Week of December 18",
  "qr": [
    {"cat": "sci",
     "text": "Clues from hardest to easiest... Name this ...",
     "ans": "photosynthesis",
     "accept": ["other spellings or names to accept"],
     "why": "One sentence shown after a miss."}
  ],
  "decks": [
    {"subject": "ela", "id": "books-authors", "name": "Books & authors", "desc": "Who wrote it?",
     "ask": "d", "rev": 0.3, "pd": "Who wrote {t}?", "pt": "Which book did {d} write?",
     "items": "Holes | Louis Sachar\nHatchet | Gary Paulsen"}
  ]
}
```

**Toss-ups (`qr`)**
- `cat`: `sci` science, `ss` social studies, `la` language arts, `ah` arts & humanities, `math`.
- `text`: 20–900 characters, written to be read aloud. Start with harder clues and end with an easy giveaway ("Name this..."), like a real Quick Recall toss-up. Write numbers and symbols the way they should be spoken.
- `ans`: the main answer. Start it with `=` for spelling words that must be typed exactly (`"=rhythm"`). Otherwise the app forgives small typos and leading words like "the".
- `accept`: other answers to count as right (last names, alternate spellings, singular/plural).
- `why`: optional, shown after a miss.

**Decks (`decks`)** become flashcard topics under the subject (`math`, `sci`, `ss`, `ela`, `geo`). Each line of `items` is `term | definition`. Optional extras after another ` | `: `~an example`, `#group` (cards in the same group are never offered as each other's wrong choices), or `wrong one; wrong two; wrong three` for a question deck. `ask` is the side students answer (`t` term, `d` definition); `pt` and `pd` are the question wording, with `{t}` and `{d}` filled in; `rev` is how often (0–1) to ask the other way around.
