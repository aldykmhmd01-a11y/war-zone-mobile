# WAR ZONE 3D — Android project

مشروع Android أصلي بلغة Java وOpenGL ES 2.0، لا يحتاج Godot. يحتوي مشهداً ثلاثي الأبعاد خفيفاً وتحكماً لمسياً أولياً وأزرار إنشاء/محاولة الانضمام لشبكة LAN.

## مهم بخصوص التحويل من Termux
ملف ZIP هو **مصدر تطبيق Android** وليس APK جاهزاً. البناء المحلي يتطلب Java + Gradle + Android SDK platform 35 + build-tools. Termux على ARM لا يوفر دائماً حزمة Android SDK كاملة قابلة للتشغيل؛ لذلك أرفقنا GitHub Actions لبناء APK على خادم Linux إذا رفعت المشروع إلى GitHub وشغّلت Actions.

## أمر فك الضغط
ضع الملف في `~/storage/downloads/` ثم:
```bash
rm -rf ~/war-zone-mobile
unzip -o ~/storage/downloads/war-zone-mobile.zip -d ~
cd ~/war-zone-mobile
chmod +x build.sh
bash build.sh
```

## ملاحظة صريحة عن النسخة
هذه قاعدة لعبة قابلة للبناء وليست لعبة حرب تجارية مكتملة. مشهد OpenGL مولّد برمجياً؛ نظام الشبكة الحالي اختبار اتصال/echo أولي وليس مزامنة لاعبين وقتال كاملة. لا تعتبر اللعب الجماعي مكتملاً قبل تطوير بروتوكول مزامنة موثوق واختباره على عدة هواتف.
