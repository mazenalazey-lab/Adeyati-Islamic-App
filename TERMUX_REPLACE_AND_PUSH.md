# استبدال ملفات المستودع ورفع المصدر عبر Termux

1. استخرج حزمة `Adeyati-Complete-Source-Ready.zip` في مجلد مستقل داخل `Projects`.
2. افتح Termux وثبّت Git وPython إذا لم يكونا مثبتين:

```bash
pkg update
pkg install git python
termux-setup-storage
```

3. شغّل السكربت مع تمرير مسار مستودع GitHub المحلي القديم. عدّل المسارين حسب مكان الملفات عندك:

```bash
bash "$HOME/storage/shared/Projects/Adeyati-Complete-Source/tools/termux_replace_and_push.sh" \
"$HOME/storage/shared/Projects/Adeyati-GitHub-Actions-source"
```

إذا كان اسم مجلد الحزمة مختلفًا، غيّر المسار الأول فقط.

## ماذا يفعل السكربت؟

- يتأكد أن مجلد المصدر يحتوي ملفات Gradle وREADME وسير عمل GitHub Actions.
- يتحقق أن `origin` هو `mazenalazey-lab/Adeyati-Islamic-App`.
- يتوقف إذا كانت هناك تعديلات محلية غير محفوظة.
- ينشئ فرعًا احتياطيًا قبل الاستبدال.
- يحذف الملفات القديمة المتتبعة في Git من نسخة العمل فقط، ثم ينسخ المصدر الجديد.
- لا يحذف مجلد `.git` ولا يحذف المستودع على GitHub.
- يشغّل فحوصات بيانات القرآن والتجويد والأدعية.
- يطلب منك كتابة `PUSH` قبل تنفيذ commit وpush.

## بعد الرفع

افتح:
https://github.com/mazenalazey-lab/Adeyati-Islamic-App/actions

انتظر تشغيل **Android CI**. لا تعتمد ملف APK إلا إذا انتهى التشغيل بحالة Success وظهر Artifact. فحوصات البيانات وحدها لا تثبت نجاح ترجمة Kotlin أو بناء APK.
