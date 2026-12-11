<div align="center">

# مسلم | Muslim

**رفيقك الهادئ للقرآن الكريم والأدعية**

[![Android CI](https://github.com/mazenalazey-lab/Adeyati-Islamic-App/actions/workflows/android-ci.yml/badge.svg?branch=main)](https://github.com/mazenalazey-lab/Adeyati-Islamic-App/actions/workflows/android-ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)](https://developer.android.com/compose)

*واجهة عربية هادئة · قراءة مريحة · يعمل دون اتصال بالإنترنت*

</div>

---

## عن التطبيق

**مسلم** تطبيق أندرويد يجمع المصحف الشريف والأدعية القرآنية وأدعية الأنبياء في تجربة عربية واضحة وهادئة. صُممت الواجهة لتضع القراءة في المقدمة، وتقلل ازدحام العناصر، وتمنح القارئ تحكمًا مباشرًا في حجم الخط والتنقل وحفظ موضع القراءة.

التطبيق مبني باستخدام Kotlin وJetpack Compose، ويعتمد على بيانات محلية للقرآن والأدعية؛ لذلك يمكن الوصول إلى المحتوى الأساسي دون الحاجة إلى اتصال دائم بالإنترنت.

## ما الذي يقدمه؟

### تجربة المصحف
- فهرس للسور مع معلومات السورة.
- قراءة القرآن بالرسم العثماني من بيانات المشروع.
- عرض المصحف بحسب الصفحات، مع التنقل السابق والتالي والانتقال إلى صفحة محددة.
- تكبير وتصغير خط القراءة مع حفظ الحجم المختار.
- تمييز موضع الآية عند فتحها من البحث أو من مرجع دعاء.
- حفظ موضع القراءة الحالي في العلامات المرجعية، والعودة إليه لاحقًا.
- بسملة مستقلة ومتمركزة أسفل اسم السورة عند بداية السورة، مع فواصل زخرفية.
- مساحة قراءة أكثر هدوءًا وتباعدًا لتقليل التزاحم أثناء القراءة.

### ألوان التجويد
- ألوان بصرية لتمييز مواضع أحكام التجويد داخل الآيات.
- مفتاح مختصر يوضح اسم الحكم ولونه دون شروح طويلة.
- إمكانية تشغيل ألوان التجويد أو إيقافها.

> الألوان وسيلة مساعدة للتعلّم والمراجعة، ولا تغني عن التلقي والمشافهة على يد معلّم مؤهل.

### الأدعية
- أدعية من القرآن الكريم.
- أدعية الأنبياء.
- عرض مراجع كل دعاء باسم السورة ورقم الآية، مع فصل المراجع عند تعدد السور.
- نسخ نص الدعاء، وإضافته إلى المفضلة، والانتقال إلى موضعه في المصحف.

## الخصوصية والعمل دون اتصال

يعتمد التطبيق على ملفات بيانات محلية للمحتوى القرآني والأدعية، ويستخدم Room لحفظ المفضلة والعلامات المرجعية على الجهاز. لا يتطلب استخدام ميزات القراءة الأساسية تسجيل حساب.

## التقنيات

| التقنية | الاستخدام |
|---|---|
| Kotlin | لغة التطبيق |
| Jetpack Compose | بناء الواجهات |
| Material 3 | مكونات الواجهة |
| Room | المفضلة والعلامات المرجعية |
| Coroutines / Flow | العمليات غير المتزامنة وتحديث الواجهات |
| Gson | قراءة ملفات JSON |
| Gradle | البناء وإدارة الاعتماديات |
| GitHub Actions | الفحص والاختبارات وبناء APK |

## بنية المشروع

```text
.github/workflows/   سير عمل الفحص والبناء الآلي
app/src/main/java/   شيفرة Kotlin وواجهات Compose
app/src/main/assets/ ملفات القرآن والأدعية والتجويد والخط
validation/          فحوصات سلامة البيانات
scripts/             أدوات التحقق
docs/                توثيق المشروع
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

### بناء نسخة Debug

```bash
gradle :app:testDebugUnitTest --no-daemon
gradle :app:assembleDebug --no-daemon
```

ملف APK الناتج:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### البناء عبر GitHub Actions

يوجد سير العمل في:

```text
.github/workflows/android-ci.yml
```

يعمل عند الدفع إلى `main` أو فتح Pull Request، ويمكن تشغيله يدويًا من تبويب **Actions**. بعد نجاح التشغيل، افتح أحدث عملية بناء ثم قسم **Artifacts** لتنزيل نسخة Debug المخصصة للاختبار.

نجاح فحوصات البيانات وحده لا يعني أن APK بُني بنجاح؛ تحقق من حالة الاختبارات والبناء في **Actions**.

## مصادر البيانات والتراخيص

- **نص القرآن العثماني:** Tanzil Project، إصدار Tanzil Quran Text (Uthmani) 1.1. راجع [TANZIL_ATTRIBUTION.md](TANZIL_ATTRIBUTION.md).
- **بيانات التجويد:** راجع [TAJWEED_ATTRIBUTION.md](TAJWEED_ATTRIBUTION.md).
- **الخط العثماني:** راجع [FONT-LICENSE.txt](FONT-LICENSE.txt).

يرجى الالتزام بشروط النسب والتراخيص قبل إعادة توزيع البيانات أو الخطوط.

## المساهمة والإبلاغ عن الأخطاء

يمكنك فتح Issue لاقتراح تحسين أو الإبلاغ عن خلل. أرفق خطوات إعادة إنتاج المشكلة، ونوع الجهاز وإصدار Android، وسجل البناء إن توفر.

## المطوّر

**Mazen Alazey**

- البريد: [mazenalazey@gmail.com](mailto:mazenalazey@gmail.com)
- Instagram: [@1l8.1_](https://www.instagram.com/1l8.1_/)
- GitHub: [mazenalazey-lab](https://github.com/mazenalazey-lab)

---

<div align="center">

صُنع بعناية ليكون القرآن أقرب، والقراءة أهدأ.

</div>
