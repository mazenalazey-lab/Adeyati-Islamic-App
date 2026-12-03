# رفع المشروع من Termux

بعد فك ضغط الحزمة واستبدال ملفات مجلد المشروع الحالي بهذه الملفات، نفّذ من داخل مجلد المشروع:

```bash
git add -A
git commit -m "Prepare Adeyati for GitHub Actions build"
git push origin main
```

ثم افتح تبويب **Actions** في مستودع GitHub. افتح تشغيل **Android CI**؛ عند نجاحه ستجد APK في **Artifacts** باسم `Adeyati-debug-...`.

إذا كان الفرع الافتراضي في مستودعك ليس `main`، استخدم اسم الفرع الفعلي بدلًا منه في أمر `git push`.

لا يتضمن هذا الإجراء رفعًا تلقائيًا من المساعد؛ الرفع يتم من Termux على جهازك.
