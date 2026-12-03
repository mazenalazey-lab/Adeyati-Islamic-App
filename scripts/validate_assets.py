#!/usr/bin/env python3
"""Offline integrity checks for the bundled Quran and dua assets."""
import json
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app/src/main/assets"

quran = json.loads((ASSETS / "quran.json").read_text(encoding="utf-8"))
xml_root = ET.parse(ASSETS / "quran-uthmani.xml").getroot()
xml_suras = xml_root.findall("sura")
assert len(quran) == len(xml_suras) == 114, "Expected 114 surahs"

ayah_total = 0
pages = set()
for expected_id, (json_sura, xml_sura) in enumerate(zip(quran, xml_suras), 1):
    assert json_sura["id"] == expected_id
    assert int(xml_sura.attrib["index"]) == expected_id
    xml_ayas = xml_sura.findall("aya")
    json_ayas = json_sura["ayas"]
    assert len(json_ayas) == len(xml_ayas), f"Ayah count mismatch in surah {expected_id}"
    assert json_sura["name"] == xml_sura.attrib["name"]
    for ayah_id, (j_ayah, x_ayah) in enumerate(zip(json_ayas, xml_ayas), 1):
        assert j_ayah["id"] == ayah_id
        assert j_ayah["text"] == x_ayah.attrib["text"], f"Uthmani text mismatch {expected_id}:{ayah_id}"
        page = int(j_ayah["page"])
        assert 1 <= page <= 604, f"Invalid page at {expected_id}:{ayah_id}: {page}"
        pages.add(page)
        ayah_total += 1
assert ayah_total == 6236, f"Expected 6236 ayahs, got {ayah_total}"
assert pages == set(range(1, 605)), "Page map must cover all 604 pages"

q_duas = json.loads((ASSETS / "duas/quranic_duas.json").read_text(encoding="utf-8"))
p_duas = json.loads((ASSETS / "duas/prophets_duas.json").read_text(encoding="utf-8"))
categories = json.loads((ASSETS / "duas/categories.json").read_text(encoding="utf-8"))
all_ids = {d["id"] for d in q_duas + p_duas}
assert len(all_ids) == len(q_duas) + len(p_duas), "Duplicate dua IDs"
for category in categories:
    assert category["duaIds"], f"Empty category: {category['id']}"
    for ref in category["duaIds"]:
        assert ref["duaId"] in all_ids, f"Broken dua reference: {category['id']} -> {ref['duaId']}"

print(f"PASS: {len(quran)} surahs, {ayah_total} ayahs, all 604 pages")
print("PASS: Uthmani display text matches the supplied Tanzil XML exactly")
print(f"PASS: {len(q_duas)} Quranic duas, {len(p_duas)} prophets' duas, {len(categories)} valid categories")
