import json
import os

def validate():
    with open('app/src/main/assets/quran.json', 'r', encoding='utf-8') as f:
        quran_data = json.load(f)
        
    with open('app/src/main/assets/duas/prophets_duas.json', 'r', encoding='utf-8') as f:
        duas_data = json.load(f)

    quran_lookup = {}
    for surah in quran_data:
        s_id = surah['id']
        quran_lookup[s_id] = {}
        for aya in surah['ayas']:
            quran_lookup[s_id][aya['id']] = aya['text']

    errors = []
    seen_references = set()
    prophets_count = {}
    multi_ayah_count = 0
    review_count = 0
    conflict_count = 0
    
    for idx, dua in enumerate(duas_data):
        dua_id = dua.get('id')
        prophet = dua.get('prophet')
        
        if not prophet:
            errors.append(f"Index {idx} is missing prophet.")
        else:
            prophets_count[prophet] = prophets_count.get(prophet, 0) + 1
            
        refs = dua.get('ayahReferences', [])
        if not refs:
            errors.append(f"Dua {prophet} at {idx} has no ayahReferences.")
            
        if len(refs) > 1:
            multi_ayah_count += 1
            # Check sequential order
            for i in range(1, len(refs)):
                prev = refs[i-1]
                curr = refs[i]
                if prev['surahNumber'] != curr['surahNumber']:
                    pass # Across surahs, very rare in a single dua
                else:
                    if curr['ayahNumber'] != prev['ayahNumber'] + 1:
                        errors.append(f"Dua {prophet} at {idx} has non-sequential multi-ayahs: {prev} to {curr}")
            
        ref_tuple_list = []
        for ref in refs:
            s_num = ref.get('surahNumber')
            a_num = ref.get('ayahNumber')
            ref_tuple_list.append(f"{s_num}:{a_num}")
            
            if s_num not in quran_lookup:
                errors.append(f"Dua {prophet}: Surah {s_num} not found in Quran data.")
            elif a_num not in quran_lookup[s_num]:
                errors.append(f"Dua {prophet}: Ayah {a_num} not found in Surah {s_num}.")
                
        if 'text' in dua or 'quranText' in dua:
            errors.append(f"Dua {prophet} contains manual Quranic text.")
            
        ref_sig = ",".join(ref_tuple_list)
        if ref_sig in seen_references:
            errors.append(f"Dua {prophet} is a duplicate (same ayah references: {ref_sig}).")
        seen_references.add(ref_sig)
        
        if not dua.get('sourceReferences'):
            errors.append(f"Dua {prophet} has no sourceReferences.")
            
        status = dua.get('verificationStatus')
        if status not in ['verified', 'review', 'conflict']:
            errors.append(f"Dua {prophet} has invalid verificationStatus: {status}")
        if status == 'review':
            review_count += 1
        if status == 'conflict':
            conflict_count += 1
            
        if not dua.get('meaning'):
            errors.append(f"Dua {prophet} is missing meaning.")

    if errors:
        print("Validation Failed:")
        for e in errors:
            print("-", e)
        exit(1)
    else:
        print("Validation Passed Successfully!")
        print(f"Total Prophets: {len(prophets_count)}")
        print(f"Total Duas: {len(duas_data)}")
        print(f"Multi-Ayah Duas: {multi_ayah_count}")
        print(f"Conflicts: {conflict_count}")
        print(f"Needs Review: {review_count}")
        print("Prophet Breakdown:")
        for p, count in prophets_count.items():
            print(f"- {p}: {count}")

if __name__ == '__main__':
    validate()
