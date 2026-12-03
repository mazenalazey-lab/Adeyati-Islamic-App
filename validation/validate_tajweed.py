import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
quran_path = ROOT / "app/src/main/assets/quran.json"
tajweed_path = ROOT / "app/src/main/assets/tajweed_annotations.json"

quran = json.loads(quran_path.read_text(encoding="utf-8"))
tajweed = json.loads(tajweed_path.read_text(encoding="utf-8"))

ayahs = {(s["id"], a["id"]): a["text"] for s in quran for a in s["ayas"]}
rows = {(r["surah"], r["ayah"]): r for r in tajweed}

assert len(ayahs) == 6236, f"Expected 6236 Quran ayahs, got {len(ayahs)}"
assert len(tajweed) == 6236, f"Expected 6236 Tajweed rows, got {len(tajweed)}"
assert len(rows) == len(tajweed), "Duplicate Tajweed surah/ayah keys"
assert set(rows) == set(ayahs), "Tajweed rows do not cover exactly the Quran ayahs"

span_count, rules = 0, set()
for key, row in rows.items():
    text = ayahs[key]
    for span in row.get("annotations", []):
        start, end, rule = span["start"], span["end"], span["rule"]
        assert isinstance(start, int) and isinstance(end, int), (key, span)
        assert 0 <= start < end <= len(text), (key, len(text), span)
        assert isinstance(rule, str) and rule, (key, span)
        span_count += 1
        rules.add(rule)

print(f"Tajweed validation passed: {len(rows)} ayahs, {span_count} spans, {len(rules)} rules.")
