import json

def validate():
    with open('app/src/main/assets/quran.json', 'r', encoding='utf-8') as f:
        quran_data = json.load(f)
        
    with open('app/src/main/assets/duas/quranic_duas.json', 'r', encoding='utf-8') as f:
        duas_data = json.load(f)

    # Build quick lookup for Quran
    quran_lookup = {}
    for surah in quran_data:
        s_id = surah['id']
        quran_lookup[s_id] = {}
        for aya in surah['ayas']:
            quran_lookup[s_id][aya['id']] = aya['text']

    errors = []
    seen_references = set()
    
    for idx, dua in enumerate(duas_data):
        dua_id = dua.get('id')
        title = dua.get('title', 'Unknown')
        
        # 1. & 2. & 3. Check references
        refs = dua.get('ayahReferences', [])
        if not refs:
            errors.append(f"Dua {title} has no ayahReferences.")
            
        ref_tuple_list = []
        for ref in refs:
            s_num = ref.get('surahNumber')
            a_num = ref.get('ayahNumber')
            ref_tuple_list.append(f"{s_num}:{a_num}")
            
            if s_num not in quran_lookup:
                errors.append(f"Dua {title}: Surah {s_num} not found in Quran data.")
            elif a_num not in quran_lookup[s_num]:
                errors.append(f"Dua {title}: Ayah {a_num} not found in Surah {s_num}.")
                
        # 4. No manual text
        if 'text' in dua or 'quranText' in dua:
            errors.append(f"Dua {title} contains manual Quranic text.")
        if dua.get('textSource') != 'quran.json':
            errors.append(f"Dua {title} textSource is not quran.json")
            
        # 5. Duplicates
        ref_sig = ",".join(ref_tuple_list)
        if ref_sig in seen_references:
            errors.append(f"Dua {title} is a duplicate (same ayah references).")
        seen_references.add(ref_sig)
        
        # 6. Source
        if not dua.get('sourceReferences'):
            errors.append(f"Dua {title} has no sourceReferences.")
            
        # 7. Verification Status
        status = dua.get('verificationStatus')
        if status not in ['verified', 'review']:
            errors.append(f"Dua {title} has invalid verificationStatus: {status}")
            
        # 8. Meaning
        if not dua.get('meaning'):
            errors.append(f"Dua {title} is missing meaning.")
            
        # 10. Categories
        if not dua.get('categories'):
            errors.append(f"Dua {title} has no categories.")

    if errors:
        print("Validation Failed:")
        for e in errors:
            print("-", e)
        exit(1)
    else:
        print("Validation Passed Successfully!")
        print(f"Total Confirmed Duas: {len(duas_data)}")

if __name__ == '__main__':
    validate()
