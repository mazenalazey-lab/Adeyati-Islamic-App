<div align="center">

# المسلم | AlMuslim — Adeyati

**تطبيق أندرويد للقرآن الكريم والأدعية وأحكام التجويد**

[![Android CI](https://github.com/mazenalazey-lab/Adeyati-Islamic-App/actions/workflows/android-ci.yml/badge.svg?branch=main)](https://github.com/mazenalazey-lab/Adeyati-Islamic-App/actions/workflows/android-ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)](https://developer.android.com/compose)

*Arabic-first · RTL · Offline Quran data · Tajweed annotations*

</div>

---

## نبذة

**المسلم (Adeyati)** تطبيق أندرويد يهدف إلى توفير تجربة عربية لقراءة القرآن الكريم والاطلاع على الأدعية القرآنية وأدعية الأنبياء. بُني التطبيق باستخدام Kotlin وJetpack Compose، ويضم بيانات محلية للقرآن والأدعية وعلامات التجويد.

المشروع مفتوح المصدر وقيد التطوير. نجاح فحوصات البيانات لا يعني وحده أن ملف APK النهائي قد بُني؛ حالة البناء الفعلية تظهر في تبويب **Actions** بالمستودع.

## المزايا

### المصحف والقراءة
- فهرس السور مع تصنيف السور المكية والمدنية.
- عرض النص القرآني بالرسم العثماني اعتمادًا على ملفات المشروع.
- عرض المصحف بحسب صفحات المصحف الـ604، مع التنقل بين الصفحات والانتقال إلى رقم صفحة.
- إظهار اسم السورة ونوعها ورقم الجزء ورقم الصفحة ضمن واجهة القراءة.
- بسملة مزخرفة عند بداية السور التي تبدأ بالبسملة، مع استثناء سورة التوبة.
- إطار ورقي وزخارف إسلامية وعلامات آيات مزخرفة.
- حفظ آخر موضع قراءة تلقائيًا.
- إضافة علامات مرجعية للآيات والصفحات، مع عرضها وإدارتها.
- البحث داخل السورة الحالية من شاشة القراءة، والبحث العام في المصحف من شاشة البحث.

### التجويد
- إظهار ألوان وعلامات التجويد المرتبطة بمواضع النص.
- شاشة مرجعية لأحكام التجويد.
- إمكانية تشغيل أو إيقاف ألوان التجويد من الإعدادات.

> ألوان التجويد مساعدة بصرية فقط، ولا تغني عن التلقي والمشافهة أو مراجعة معلّم مؤهل.

### الأدعية
- الأدعية القرآنية.
- أدعية الأنبياء.
- تصنيفات الأدعية.
- المفضلة والبحث.

## التقنيات

| التقنية | الاستخدام |
|---|---|
| Kotlin | لغة التطبيق |
| Jetpack Compose | واجهات أندرويد |
| Material 3 | مكونات الواجهة |
| Room | تخزين المفضلة والعلامات المرجعية |
| Kotlin Coroutines / Flow | العمليات غير المتزامنة ومراقبة البيانات |
| Gson | قراءة ملفات JSON |
| Gradle | البناء وإدارة الاعتماديات |
| GitHub Actions | التحقق والاختبارات وبناء APK |

## بنية المشروع

```text
.github/workflows/android-ci.yml   فحص وبناء Android آليًا
app/src/main/java/                 شيفرة Kotlin وواجهات Compose
app/src/main/assets/               القرآن والأدعية وبيانات التجويد والخط
validation/                        فحوصات سلامة البيانات
scripts/                           أدوات التحقق
docs/                              توثيق المشروع
```

## البناء والتحقق

### المتطلبات
- JDK 17
- Android SDK مع Android Platform 36 وBuild Tools 36.0.0
- Gradle 9.3.1
- Python 3.12 لفحوصات البيانات

### فحوصات البيانات

من مجلد المشروع:

```bash
python validation/validate_quran.py
python validation/validate_tajweed.py
python validation/validate_categories.py
python validation/validate_quranic_duas.py
python validation/validate_prophets_duas.py
python scripts/validate_assets.py
```

### بناء APK

```bash
gradle :app:testDebugUnitTest --no-daemon
gradle :app:assembleDebug --no-daemon
```

ملف APK التجريبي الناتج:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### البناء عبر GitHub Actions

يحتوي المستودع على سير العمل:

```text
.github/workflows/android-ci.yml
```

يعمل عند الدفع إلى `main` أو فتح Pull Request، ويمكن تشغيله يدويًا من تبويب **Actions**. ينفّذ فحوصات البيانات، واختبارات Android، ثم يبني نسخة Debug ويرفعها كـ Artifact.

لتنزيلها: افتح أحدث تشغيل ناجح في **Actions** ثم قسم **Artifacts**. نسخة Debug مخصصة للاختبار وليست إصدارًا إنتاجيًا موقّعًا.

## مصادر البيانات والتراخيص

- **نص القرآن العثماني:** Tanzil Project، إصدار Tanzil Quran Text (Uthmani) 1.1، وفق شروط النسب والترخيص الموضحة في [TANZIL_ATTRIBUTION.md](TANZIL_ATTRIBUTION.md).
- **بيانات التجويد:** راجع [TAJWEED_ATTRIBUTION.md](TAJWEED_ATTRIBUTION.md) لمعرفة مصدر مجموعة البيانات والترخيص وحدود استخدامها.
- **الخط العثماني:** ملف الخط المرفق داخل أصول التطبيق؛ تفاصيل الترخيص في [FONT-LICENSE.txt](FONT-LICENSE.txt).

يرجى مراجعة ملفات الإسناد المرفقة قبل إعادة توزيع البيانات أو الخطوط.

## المساهمة والإبلاغ عن الأخطاء

يمكن فتح Issue في GitHub لاقتراح تحسين أو الإبلاغ عن خلل. يرجى إرفاق خطوات إعادة إنتاج المشكلة وسجل البناء عند توفره.

## المطوّر

**Mazen Alazey**

- البريد: [mazenalazey@gmail.com](mailto:mazenalazey@gmail.com)
- Instagram: [@1l8.1_](https://www.instagram.com/1l8.1_/)
- GitHub: [mazenalazey-lab](https://github.com/mazenalazey-lab)

---

<div align="center">

صُنع بعناية لخدمة القرآن الكريم والأدعية.

</div>
