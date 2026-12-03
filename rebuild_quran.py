import json
import xml.etree.ElementTree as ET
import re

def remove_diacritics(text):
    return re.sub(r'[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06DC\u06DF-\u06E8\u06EA-\u06ED]', '', text)

def rebuild():
    with open('quran-data.xml', 'r', encoding='utf-8') as f:
        meta_xml = f.read()
    with open('quran-uthmani.xml', 'r', encoding='utf-8') as f:
        quran_xml = f.read()
    
    meta_root = ET.fromstring(meta_xml)
    quran_root = ET.fromstring(quran_xml)
    
    suras_meta = {}
    for s in meta_root.find('suras').findall('sura'):
        suras_meta[int(s.get('index'))] = {
            'name': s.get('name'),
            'transliteration': s.get('tname'),
            'translation': s.get('ename'),
            'type': s.get('type'),
            'total_verses': int(s.get('ayas'))
        }
        
    pages = {}
    for p in meta_root.find('pages').findall('page'):
        pages[int(p.get('index'))] = (int(p.get('sura')), int(p.get('aya')))
        
    hizb_quarters = {}
    for h in meta_root.find('hizbs').findall('quarter'):
        hizb_quarters[int(h.get('index'))] = (int(h.get('sura')), int(h.get('aya')))
        
    juzs = {}
    for j in meta_root.find('juzs').findall('juz'):
        juzs[int(j.get('index'))] = (int(j.get('sura')), int(j.get('aya')))
        
    def get_page(sura, aya):
        page = 1
        for p, (s, a) in sorted(pages.items()):
            if (sura > s) or (sura == s and aya >= a):
                page = p
        return page
        
    def get_juz(sura, aya):
        juz = 1
        for j, (s, a) in sorted(juzs.items()):
            if (sura > s) or (sura == s and aya >= a):
                juz = j
        return juz
        
    def get_hizb(sura, aya):
        quarter = 1
        for q, (s, a) in sorted(hizb_quarters.items()):
            if (sura > s) or (sura == s and aya >= a):
                quarter = q
        hizb = ((quarter - 1) // 4) + 1
        return hizb

    output = []
    
    for sura_elem in quran_root.findall('sura'):
        sura_idx = int(sura_elem.get('index'))
        meta = suras_meta[sura_idx]
        
        ayas = []
        for aya_elem in sura_elem.findall('aya'):
            aya_idx = int(aya_elem.get('index'))
            text = aya_elem.get('text')
            
            # Bismillah logic
            if aya_idx == 1 and sura_idx != 1 and sura_idx != 9:
                bismillah = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ "
                if text.startswith(bismillah):
                    text = text[len(bismillah):]
                elif text.startswith("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"):
                    text = text[len("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"):]
                    
            ayas.append({
                "id": aya_idx,
                "text": text.strip(),
                "text_search": remove_diacritics(text).replace('ٱ', 'ا').strip(),
                "juz": get_juz(sura_idx, aya_idx),
                "hizb": get_hizb(sura_idx, aya_idx),
                "page": get_page(sura_idx, aya_idx)
            })
            
        output.append({
            "id": sura_idx,
            "name": meta['name'],
            "transliteration": meta['transliteration'],
            "translation": meta['translation'],
            "type": meta['type'],
            "total_verses": meta['total_verses'],
            "ayas": ayas
        })
        
    with open('app/src/main/assets/quran.json', 'w', encoding='utf-8') as f:
        json.dump(output, f, ensure_ascii=False, separators=(',', ':'))

rebuild()
