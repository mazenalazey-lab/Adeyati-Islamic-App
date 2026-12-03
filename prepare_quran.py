import urllib.request
import urllib.parse
import xml.etree.ElementTree as ET
import json
import os

def download_file(url, data=None):
    if data:
        data = urllib.parse.urlencode(data).encode('utf-8')
        req = urllib.request.Request(url, data=data)
    else:
        req = urllib.request.Request(url)
    with urllib.request.urlopen(req) as response:
        return response.read()

print("Downloading Uthmani XML...")
uthmani_xml_data = download_file("https://tanzil.net/pub/download/index.php", {"quranType": "uthmani", "outType": "xml", "agree": "1"})

print("Downloading Simple XML (for search)...")
simple_xml_data = download_file("https://tanzil.net/pub/download/index.php", {"quranType": "simple-clean", "outType": "xml", "agree": "1"}) # wait, let's use 'simple' or 'simple-clean'? 'simple' is better for search, 'simple-clean' removes all marks. Let's use 'simple-clean' if available, otherwise 'simple'.
# Actually 'simple' removes vowels. Let's use 'simple' to be safe.

print("Downloading Metadata XML...")
metadata_xml_data = download_file("http://tanzil.net/res/text/metadata/quran-data.xml")

print("Parsing XMLs...")
uthmani_root = ET.fromstring(uthmani_xml_data)
simple_root = ET.fromstring(simple_xml_data)
meta_root = ET.fromstring(metadata_xml_data)

# Extract metadata
suras_meta = {}
for sura in meta_root.find('suras').findall('sura'):
    index = int(sura.get('index'))
    suras_meta[index] = {
        'name': sura.get('name'),
        'tname': sura.get('tname'),
        'ename': sura.get('ename'),
        'type': sura.get('type'),
        'ayas': int(sura.get('ayas'))
    }

# Read partitions (juz, hizb, page, etc.)
# Tanzil specifies start locations for partitions
def build_partition_map(element_name, item_name):
    part_map = {}
    parent = meta_root.find(element_name)
    if parent is not None:
        for item in parent.findall(item_name):
            sura = int(item.get('sura'))
            aya = int(item.get('aya'))
            index = int(item.get('index'))
            part_map[(sura, aya)] = index
    return part_map

juzs_map = build_partition_map('juzs', 'juz')
hizbs_map = build_partition_map('hizbs', 'hizb')
pages_map = build_partition_map('pages', 'page')

# We need to carry forward the partition index to all subsequent ayahs until a new partition starts
quran_data = []

current_juz = 1
current_hizb = 1
current_page = 1

for sura_idx, sura_el in enumerate(uthmani_root.findall('sura')):
    sura_num = int(sura_el.get('index'))
    simple_sura_el = simple_root.findall('sura')[sura_idx]
    
    sura_obj = {
        'id': sura_num,
        'name': suras_meta[sura_num]['name'],
        'tname': suras_meta[sura_num]['tname'],
        'ename': suras_meta[sura_num]['ename'],
        'type': suras_meta[sura_num]['type'],
        'total_ayas': suras_meta[sura_num]['ayas'],
        'ayas': []
    }
    
    for aya_idx, aya_el in enumerate(sura_el.findall('aya')):
        aya_num = int(aya_el.get('index'))
        simple_aya_el = simple_sura_el.findall('aya')[aya_idx]
        
        # Check partitions
        if (sura_num, aya_num) in juzs_map:
            current_juz = juzs_map[(sura_num, aya_num)]
        if (sura_num, aya_num) in hizbs_map:
            current_hizb = hizbs_map[(sura_num, aya_num)]
        if (sura_num, aya_num) in pages_map:
            current_page = pages_map[(sura_num, aya_num)]
            
        aya_obj = {
            'id': aya_num,
            'text': aya_el.get('text'),
            'text_search': simple_aya_el.get('text'),
            'juz': current_juz,
            'hizb': current_hizb,
            'page': current_page
        }
        
        if aya_el.get('bismillah'):
            aya_obj['bismillah'] = aya_el.get('bismillah')
            
        sura_obj['ayas'].append(aya_obj)
        
    quran_data.append(sura_obj)

# Validation
errors = []

# 1. 114 suras
if len(quran_data) != 114:
    errors.append(f"Number of suras is {len(quran_data)}, expected 114.")

total_ayas = 0
for i, sura in enumerate(quran_data):
    sura_num = i + 1
    # 2. Correct surah order
    if sura['id'] != sura_num:
        errors.append(f"Surah order mismatch at index {i}: id {sura['id']} != {sura_num}")
    
    # 3. Correct number of ayahs per surah
    if len(sura['ayas']) != sura['total_ayas']:
        errors.append(f"Ayah count mismatch in Surah {sura_num}: found {len(sura['ayas'])}, expected {sura['total_ayas']}")
        
    total_ayas += len(sura['ayas'])
    
    # 4. Check ayah numbers and texts
    for j, aya in enumerate(sura['ayas']):
        aya_num = j + 1
        if aya['id'] != aya_num:
            errors.append(f"Ayah order mismatch in Surah {sura_num} at index {j}: id {aya['id']} != {aya_num}")
        
        if not aya['text'] or aya['text'].strip() == "":
            errors.append(f"Empty text in Surah {sura_num} Ayah {aya_num}")

if total_ayas != 6236:
    errors.append(f"Total ayahs is {total_ayas}, expected 6236.")

if errors:
    print("VALIDATION ERRORS:")
    for e in errors:
        print(e)
    with open("DATA_REVIEW_REQUIRED.txt", "w") as f:
        f.write("\n".join(errors))
else:
    print("Validation passed. Total Ayahs:", total_ayas)

# Create assets folder
os.makedirs("app/src/main/assets", exist_ok=True)

print("Writing JSON...")
with open("app/src/main/assets/quran.json", "w", encoding='utf-8') as f:
    json.dump(quran_data, f, ensure_ascii=False, separators=(',', ':'))

print("Done.")
