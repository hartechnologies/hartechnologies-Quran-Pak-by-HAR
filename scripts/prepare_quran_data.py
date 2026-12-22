#!/usr/bin/env python3
"""Fetch pinned Quran datasets and validate chapter/verse integrity."""
import json
import pathlib
import urllib.request

ROOT = pathlib.Path("app/src/main/assets")
ROOT.mkdir(parents=True, exist_ok=True)
REV = "f32a94c1d49f60ac7e2c711a67e386042bfc5a3f"
FILES = {
    "quran_uthmani.json": "data/tanzil/uthmani.json",
    "translation_urdu_junagarhi.json": "data/quranenc/urdu_junagarhi.json",
    "translation_english_saheeh.json": "data/quranenc/english_saheeh.json",
}
EXPECTED_CHAPTERS = 114
EXPECTED_VERSES = 6236
for filename, relative in FILES.items():
    url = f"https://raw.githubusercontent.com/risan/quran-json/{REV}/{relative}"
    request = urllib.request.Request(url, headers={"User-Agent": "QuranPakByHAR-build"})
    with urllib.request.urlopen(request, timeout=60) as response:
        raw = response.read()
    data = json.loads(raw.decode("utf-8"))
    if len(data) != EXPECTED_CHAPTERS:
        raise SystemExit(f"{filename}: expected 114 chapters, got {len(data)}")
    total = sum(len(verses) for verses in data.values())
    if total != EXPECTED_VERSES:
        raise SystemExit(f"{filename}: expected 6236 verses, got {total}")
    for chapter, verses in data.items():
        for index, verse in enumerate(verses, start=1):
            if verse.get("chapter") != int(chapter) or verse.get("verse") != index or not verse.get("text"):
                raise SystemExit(f"{filename}: invalid verse sequence at {chapter}:{index}")
    (ROOT / filename).write_bytes(raw)
    print(f"Validated {filename}: {EXPECTED_CHAPTERS} chapters, {total} verses, {len(raw)} bytes")
