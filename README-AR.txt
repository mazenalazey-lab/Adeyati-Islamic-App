إصلاح أخطاء Kotlin الظاهرة في سجل GitHub Actions.

يحتوي الأرشيف على ملفين كاملين لاستبدالهما:
- app/src/main/java/com/example/data/DataRepository.kt
- app/src/main/java/com/example/ui/MainViewModel.kt

الإصلاح:
1. تحديد النوع List<TajweedAyahAnnotations> صراحةً عند تحميل بيانات التجويد.
2. إضافة getTajweedAnnotations إلى MainViewModel وربطها بالمستودع.

استخرج محتويات ZIP في جذر مشروع Adeyati مع استبدال الملفين الموجودين.
هذا يعالج الأخطاء الظاهرة في سجل البناء المرسل فقط. لم يتم تشغيل Gradle build هنا،
ولذلك لا أضمن خلو المشروع من أخطاء أخرى قبل تشغيل GitHub Actions مرة أخرى.
