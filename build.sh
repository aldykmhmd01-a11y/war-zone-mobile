#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
echo "=== WAR ZONE 3D APK BUILD ==="
if ! command -v java >/dev/null 2>&1; then
  echo "ثبت Java أولاً: pkg install openjdk-17"
  exit 2
fi
if ! command -v gradle >/dev/null 2>&1; then
  echo "ثبت Gradle: pkg install gradle"
  exit 2
fi
if [ -z "${ANDROID_HOME:-}" ] && [ -z "${ANDROID_SDK_ROOT:-}" ]; then
  echo "لم يتم العثور على Android SDK."
  echo "هذا المشروع يحتاج Android SDK (platform 35 و build-tools) وJDK."
  echo "يمكنك بناء APK تلقائياً على GitHub Actions باستخدام الملف المرفق."
  exit 3
fi
gradle --no-daemon assembleDebug
mkdir -p output
cp app/build/outputs/apk/debug/app-debug.apk output/WarZone3D-debug.apk
echo "APK: $PWD/output/WarZone3D-debug.apk"
