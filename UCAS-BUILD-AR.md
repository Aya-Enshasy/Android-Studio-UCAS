# UCAS Pocket Studio

نسخة تعليمية قيد التطوير ضمن مشروع UCAS Pocket Lab، مبنية على شفرة **Code on the Go 26.49** من **App Dev for All**. الإصدار الأصلي وملفات نسب العمل محفوظة تحت ترخيصه في `LICENSE` و`README.md` وشاشة About.

## ما أضيف في هذه النسخة

- اسم العرض **UCAS Pocket Studio**.
- نقطة لاستبدال أيقونة التشغيل في `app/src/main/res/values/ucas_branding.xml`. ضعي موارد الأيقونة الجديدة في `app/src/main/res` وغيّري مرجع `ucas_launcher` إليها. تعرض النسخة الحالية الأيقونة الأصلية.
- تهيئة الإضافات التي توجد في `app/src/main/assets/ucas-addons`. تنسخ كل حزمة إلى مساحة التطبيق المؤقتة ثم تمررها إلى المثبّت الأصلي. يحفظ التطبيق نتيجة التثبيت الناجحة لكل إضافة، ويحافظ على النسخ التي سبق للمستخدم تثبيتها. يُعاد تطبيق التهيئة الفاشلة عند تشغيل التطبيق التالي.
- أبقيت `applicationId` على `com.itsaky.androidide` لهذه المحاولة. نسختا UCAS والتطبيق الرسمي تحتاجان معرّفين مستقلين للتثبيت جنبًا إلى جنب. قبل تغيير المعرّف، يلزم بناء حزم Termux ومسارات JDK وGradle ومستودع Maven المحلي وفق الحزمة الجديدة، وضبط Application ID والـ authorities والأذونات الخاصة بالتطبيق والتحقق من التكاملات على هاتف.

## تجهيز الإضافات

شغّلي من مجلد المصدر عند توفر اتصال بالخادم الرسمي.

```powershell
.\Prepare-UcasAddons.ps1
```

يفحص السكربت كتالوج الموزّع، ومعرّف كل إضافة، والحد الأدنى لإصدار IDE، وبصمات الحزم ومصادرها المقابلة. يدعم وضعًا محليًا عبر `-CatalogPath` و`-DownloadDirectory` للكتالوج والحزم الرسمية الموجودة مسبقًا. أُعدّ الحصر لثلاث إضافات أساسية. يمكن تمرير `-IncludeApkAnalyzer` لتجهيزها للاختبار عندما تتوفر الحزمة المتوافقة. بعد التجهيز، اختبري الإضافات على الهاتف قبل اعتمادها.

راجع ترخيص كل مصدر مطابق وإشعاراته مع النسخة التي ستُسلّم. تصف بيانات الإضافات الأربع في لقطة المستودع التي فُحصت تراخيصها بـ `AGPL-3.0-or-later`، ويحمل جذر المستودع ملف GPL-3.0. احتفظ بالسجل ومصادر الحزم من مخرجات سكربت التجهيز. لقطة فرع main وحدها لا تثبت توافق واجهة برمجة إضافة مبنية في وقت مختلف.

## البناء المحلي

متطلبات المصدر 26.49 تشمل **Gradle 8.14.4**، و**Android SDK Platform 36**، و**JDK 17**، و**NDK 29.0.14206865**، و**CMake 3.31.6**. يتطلب أول بناء جلب التبعيات وأصول المطور الرسمية. حزم Gradle والجافا داخل التطبيق على الهاتف مستقلة عن Gradle المستخدم لبنائه على Windows.

إعداد Firebase اختياري في النسخة التعليمية. يصبح تسجيل أحداث Firebase غير نشط عند البناء بدون ملف إعداد. لتفعيل التكامل، ضعي ملف `app/google-services.json` من مشروع Firebase مخوّل ومطابق لمعرّف نسخة البناء. احتفظي بملفات إعداد الحساب وبيانات توقيع الإصدار خارج حزمة المصدر.

بعد تثبيت SDK من Android Studio واختيار المسارين الصحيحين، مرّريهما للسكربت. خيار `-GradlePath` اختياري للاستخدام مع توزيع Gradle 8.14.4 المتحقق منه والمفكوك محليًا.

```powershell
$studioJdk = 'C:\Program Files\Android\Android Studio\jbr'
$androidSdk = "$env:LOCALAPPDATA\Android\Sdk"
.\Build-UcasPocketStudio.ps1 -SdkPath $androidSdk -JavaHome $studioJdk
.\Build-UcasPocketStudio.ps1 -SdkPath $androidSdk -JavaHome $studioJdk -Artifact Release
.\Build-UcasPocketStudio.ps1 -SdkPath $androidSdk -JavaHome $studioJdk -Artifact Bundle
```

تستدعي الأوامر مهام `:app:assembleV8Debug` و`:app:assembleV8Release` و`:app:bundleV8Release` على التوالي. راجعي مخرجات `app/build/outputs` بعد النجاح. اضبطي توقيع الإصدار بمفتاح المشروع قبل توزيع أي مخرج Release. أضيفي `-Offline` عند اكتمال ذاكرة التبعيات والأصول على جهاز البناء.

لا تتضمن حزمة المصدر الحالية ملفات إضافات CGP أو ملفات APK/AAB مجمّعة. راجعي تقرير التنفيذ لمعرفة ما تم التحقق منه وموانع البناء على اللابتوب.

[مستودع التطبيق وإصدار 26.49](https://github.com/appdevforall/CodeOnTheGo/releases/tag/26.49) · [مصدر الإضافات](https://github.com/appdevforall/addons) · [كتالوج الإضافات](https://addons.appdevforall.org/)
