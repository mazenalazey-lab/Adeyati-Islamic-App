#!/usr/bin/env python3
"""Offline validation of the app Quran JSON against its bundled Tanzil XML."""
import json
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'app/src/main/assets'
quran = json.loads((ASSETS / 'quran.json').read_text(encoding='utf-8'))
xml_root = ET.parse(ASSETS / 'quran-uthmani.xml').getroot()
xml_suras = xml_root.findall('sura')
assert len(quran) == len(xml_suras) == 114, 'Expected 114 surahs'
count = 0
pages = set()
for sid, (js, xs) in enumerate(zip(quran, xml_suras), 1):
    assert js['id'] == sid == int(xs.attrib['index'])
    assert js['name'] == xs.attrib['name']
    ja, xa = js['ayas'], xs.findall('aya')
    assert len(ja) == len(xa), f'Ayah count mismatch in surah {sid}'
    for aid, (j, x) in enumerate(zip(ja, xa), 1):
        assert j['id'] == aid == int(x.attrib['index'])
        assert j['text'] == x.attrib['text'], f'Uthmani mismatch {sid}:{aid}'
        assert j['text'].strip() and '\ufffd' not in j['text']
        page = int(j['page'])
        assert 1 <= page <= 604, f'Invalid page {sid}:{aid}={page}'
        pages.add(page)
        count += 1
assert count == 6236, f'Expected 6236 ayahs, got {count}'
assert pages == set(range(1, 605)), 'Page mapping must cover 1..604'
print(f'PASS: {len(quran)} surahs / {count} ayahs / 604 pages; Uthmani strings match bundled XML exactly.')
