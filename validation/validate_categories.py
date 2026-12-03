import json

def validate():
    with open('app/src/main/assets/duas/quranic_duas.json', 'r', encoding='utf-8') as f:
        q_duas = json.load(f)
    with open('app/src/main/assets/duas/prophets_duas.json', 'r', encoding='utf-8') as f:
        p_duas = json.load(f)
        
    all_duas = q_duas + p_duas
    dua_ids = {d['id']: d for d in all_duas}
    
    with open('app/src/main/assets/duas/categories.json', 'r', encoding='utf-8') as f:
        categories = json.load(f)
        
    errors = []
    
    cat_ids = set()
    total_classified = set()
    multi_category_count = {}
    
    for c in categories:
        c_id = c['id']
        
        # 1. كل Category ID فريد
        if c_id in cat_ids:
            errors.append(f"Duplicate Category ID: {c_id}")
        cat_ids.add(c_id)
        
        # 6. لا توجد Categories فارغة بدون سبب
        if not c['duaIds']:
            errors.append(f"Category {c_id} is empty.")
            
        seen_in_cat = set()
        
        # 8. لا توجد نصوص قرآنية مكتوبة داخل categories.json
        if 'quranText' in c or 'text' in c:
            errors.append(f"Category {c_id} contains raw quran text field.")
            
        for ref in c['duaIds']:
            d_id = ref['duaId']
            
            # 2. كل Dua ID موجود / 3. لا توجد References مكسورة
            if d_id not in dua_ids:
                errors.append(f"Broken Reference in Category {c_id}: Dua ID {d_id} not found.")
            else:
                total_classified.add(d_id)
                multi_category_count[d_id] = multi_category_count.get(d_id, 0) + 1
            
            # 4. لا يوجد دعاء مكرر بسبب التصنيف
            if d_id in seen_in_cat:
                errors.append(f"Duplicate Dua {d_id} in Category {c_id}.")
            seen_in_cat.add(d_id)
            
            # 7. كل تصنيف لديه سبب واضح
            if not ref.get('reason'):
                errors.append(f"Missing reason for Dua {d_id} in Category {c_id}.")
                
            if 'quranText' in ref or 'text' in ref:
                errors.append(f"Dua ref {d_id} in Category {c_id} contains raw quran text.")

    if errors:
        print("Validation Failed:")
        for e in errors:
            print("-", e)
        exit(1)
        
    num_multi = sum(1 for c in multi_category_count.values() if c > 1)
    num_unclassified = len(dua_ids) - len(total_classified)
    
    print("Validation Passed Successfully!")
    print(f"Total Categories: {len(categories)}")
    print(f"Total Classified Duas: {len(total_classified)}")
    print(f"Duas in multiple categories: {num_multi}")
    print(f"Duas with no category: {num_unclassified}")
    print(f"Uncategorized duas (kept unassigned; no speculative classification): {num_unclassified}")
    print("\nCategory | Num Duas")
    print("-" * 30)
    for c in categories:
        print(f"{c['nameArabic']} | {len(c['duaIds'])}")

if __name__ == '__main__':
    validate()
