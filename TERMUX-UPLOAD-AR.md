# تركيب الحزمة ورفعها من Termux إلى GitHub

المستودع: `mazenalazey-lab/Adeyati-Islamic-App`

## 1) خذ نسخة احتياطية
من داخل مجلد المشروع:
```bash
cd ~/storage/shared/مشاريعي\ المتنوعه/Adeyati-GitHub-Actions-source
git status --short
git switch -c design/islamic-identity-reader
```
إذا كان لديك تغييرات غير محفوظة، احفظها أو اعمل commit قبل المتابعة. لا تتابع إذا كان `git status` يعرض تعديلات لا تعرفها.

## 2) فك الحزمة في جذر المشروع
انقل ملف ZIP إلى مجلد Download ثم:
```bash
unzip -o ~/storage/shared/Download/AlMuslim_Final_Design_Patch_Termux.zip -d .
```

## 3) افحص التغييرات وابنِ المشروع
```bash
git diff --check
./gradlew testDebugUnitTest assembleDebug
```
إذا فشل البناء، لا ترفع التغييرات بعد؛ احتفظ برسالة الخطأ كاملة لإصلاحها.

## 4) أضف الملفات المحددة
```bash
git add app/src/main/java/com/example/ui/AyahFocusScreen.kt
git add app/src/main/java/com/example/ui/BookmarksScreen.kt
git add app/src/main/java/com/example/ui/CategoriesScreen.kt
git add app/src/main/java/com/example/ui/DuaListScreen.kt
git add app/src/main/java/com/example/ui/FavoritesScreen.kt
git add app/src/main/java/com/example/ui/HomeScreen.kt
git add app/src/main/java/com/example/ui/IslamicOrnament.kt
git add app/src/main/java/com/example/ui/QuranIndexScreen.kt
git add app/src/main/java/com/example/ui/QuranReaderScreen.kt
git add app/src/main/java/com/example/ui/SearchScreen.kt
git add app/src/main/java/com/example/ui/SettingsScreen.kt
git add app/src/main/java/com/example/ui/SplashScreen.kt
git add app/src/main/java/com/example/ui/TajweedGuideScreen.kt
git add app/src/main/java/com/example/ui/theme/Color.kt
git add app/src/main/java/com/example/ui/theme/Theme.kt
git add app/src/main/java/com/example/ui/theme/Type.kt
git add app/src/main/assets/fonts/uthmanic_hafs.ttf
git status --short
```

## 5) راجع ثم ارفع
```bash
git diff --cached --check
git diff --cached --stat
git commit -m "Apply unified Islamic design and Quran reader improvements"
git push -u origin design/islamic-identity-reader
```

بعد نجاح الـ push، افتح GitHub Actions وتأكد من نجاح `testDebugUnitTest` و`assembleDebug`. ادمج الفرع إلى main بعد مراجعة نتيجة البناء فقط.

لا تستخدم `git push --force`.
