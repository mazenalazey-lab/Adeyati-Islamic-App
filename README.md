<div align="center">

# أدعيتي | Adeyati

### تطبيق أندرويد للقرآن الكريم والأدعية

<p>
  <strong>Arabic-first · Kotlin · Jetpack Compose · Material 3</strong>
</p>

<img src="docs/assets/adeyati-design-preview.png" alt="تصور تصميم واجهة تطبيق أدعيتي" width="760" />

<sub>صورة تصورية للتصميم والهوية البصرية، وليست لقطة شاشة مؤكدة من إصدار APK نهائي.</sub>

</div>

---

## نبذة عن المشروع

**أدعيتي (Adeyati)** تطبيق أندرويد يهدف إلى جمع القرآن الكريم والأدعية القرآنية وأدعية الأنبياء في واجهة عربية تدعم اتجاه الكتابة من اليمين إلى اليسار. يعتمد المشروع على Kotlin وJetpack Compose، ويضم بيانات محلية وميزات لحفظ مواضع القراءة والمفضلة.

> **حالة المشروع:** قيد التطوير والتحقق. تم رفع الشيفرة المصدرية إلى GitHub، لكن نجاح بناء APK عبر GitHub Actions لم يُؤكَّد بعد.

## الميزات الموجودة في المشروع

- فهرس سور القرآن الكريم وقارئ مرتبط ببيانات المصحف.
- نص قرآني بالرسم العثماني مع مراجع الآيات.
- بيانات الصفحات الـ604.
- الأدعية القرآنية وأدعية الأنبياء.
- تصنيفات للأدعية.
- البحث والمفضلة.
- حفظ موضع القراءة والعلامات المرجعية للمساعدة على العودة إلى الآيات.
- شاشة مرجعية لقواعد التجويد، مع بيانات علامات مرتبطة بالآيات وفق ملفات المشروع.
- واجهة عربية واتجاه RTL.

**تنبيه بخصوص التجويد:** ألوان وعلامات التجويد وسيلة مساعدة للقراءة، وليست نظامًا للاستماع إلى التلاوة أو تصحيحها، ولا تغني عن التلقي من معلّم مؤهل. راجع ملف [إسناد بيانات التجويد](TAJWEED_ATTRIBUTION.md) لمعرفة مصدر البيانات وحدود استخدامها.

## التقنيات

| التقنية | الاستخدام |
|---|---|
| Kotlin | لغة التطبيق |
| Jetpack Compose | بناء الواجهات |
| Material 3 | مكونات وتصميم الواجهة |
| Room | تخزين بيانات محلية مثل المفضلة والعلامات المرجعية |
| Gradle | إدارة البناء والاعتماديات |
| GitHub Actions | التحقق والاختبارات وبناء APK آليًا |

## بنية المشروع

```text
.github/workflows/       سير عمل Android CI
app/src/main/java/       شيفرة Kotlin وواجهات Compose
app/src/main/assets/     بيانات القرآن والأدعية
validation/              فحوصات سلامة البيانات
scripts/                 أدوات مساعدة للتحقق
```

## بناء التطبيق عبر GitHub Actions

يحتوي المستودع على سير العمل:

```text
.github/workflows/android-ci.yml
```

يُفترض أن ينفّذ سير العمل الخطوات التالية عند الدفع إلى `main` أو فتح Pull Request، كما يمكن تشغيله يدويًا من تبويب **Actions**:

1. إعداد Python وJDK 17 وAndroid SDK.
2. التحقق من ملفات القرآن والأدعية والتجويد.
3. تشغيل اختبارات Android.
4. بناء نسخة Debug APK.
5. رفع ملف APK الناتج كـ Artifact في تشغيل GitHub Actions.

### تنزيل APK بعد نجاح البناء

1. افتح تبويب **Actions** في المستودع.
2. افتح أحدث تشغيل ناجح لسير العمل **Android CI**.
3. انتقل إلى قسم **Artifacts**.
4. نزّل `Adeyati-debug-...` واستخرج ملف APK.

لن يظهر Artifact إذا فشل البناء قبل خطوة رفعه. لا تعتبر التشغيل ناجحًا إلا إذا ظهرت حالة **Success** وظهر ملف Artifact.

## التحقق من البيانات محليًا

من جذر المشروع، وبعد توفر Python 3، يمكن تشغيل الفحوصات التالية:

```bash
python validation/validate_quran.py
python validation/validate_tajweed.py
python validation/validate_categories.py
python validation/validate_quranic_duas.py
python validation/validate_prophets_duas.py
python scripts/validate_assets.py
```

## مصادر البيانات والتراخيص

- **نص القرآن بالرسم العثماني:** Tanzil Project، إصدار *Tanzil Quran Text (Uthmani) 1.1*، بترخيص **CC BY 3.0**. النص الأصلي محفوظ دون تعديل؛ راجع [TANZIL_ATTRIBUTION.md](TANZIL_ATTRIBUTION.md) و[موقع Tanzil](https://tanzil.net/download/).
- **بيانات علامات التجويد:** مشتقة من مجموعة `cpfair/quran-tajweed` برخصة **CC BY 4.0**، مع توضيح مصدر البيانات وتعديل إحداثيات المواضع في [TAJWEED_ATTRIBUTION.md](TAJWEED_ATTRIBUTION.md).

يرجى الرجوع إلى ملفات الإسناد داخل المستودع للاطلاع على تفاصيل النسب والترخيص وحدود البيانات.

## المساهمة والإبلاغ عن المشكلات

يمكن فتح **Issue** في GitHub لاقتراح تحسين أو الإبلاغ عن مشكلة، مع ذكر خطوات إعادة إنتاجها وإرفاق سجل الخطأ عند توفره.

## المطوّر

**Mazen Alazey**

- البريد الإلكتروني: [mazenalazey@gmail.com](mailto:mazenalazey@gmail.com)
- Instagram: [@1l8.1_](https://www.instagram.com/1l8.1_/)
- GitHub: [mazenalazey-lab](https://github.com/mazenalazey-lab)

---

<div align="center">

صُنع بعناية لخدمة القرآن الكريم والأدعية.

</div>
