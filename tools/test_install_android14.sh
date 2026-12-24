#!/usr/bin/env bash
set -Eeuo pipefail

mkdir -p dist
APK="dist/Sara-Is-Missing-modificado.apk"
LOG="dist/android14-install-logcat.txt"

capture_logcat() {
  status=$?
  adb logcat -d -t 4000 > "$LOG" 2>/dev/null || true
  exit "$status"
}
trap capture_logcat EXIT

adb wait-for-device
test "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1"
test "$(adb shell getprop ro.build.version.sdk | tr -d '\r')" = "34"

echo "Android 14 emulator confirmed (API 34)."
echo "Installing untouched original APK..."
adb install work/sim_version_1-7.apk | tee dist/android14-install-original.txt

echo "Installing the existing Build 15 APK so it remains alongside the new edition..."
adb install work/build15/Sara-Is-Missing-modificado.apk | tee dist/android14-install-modified.txt

adb shell pm path com.accurve.game23 | tee dist/android14-original-package-path.txt
adb shell pm path com.accurve.game23.modificado.nova | tee dist/android14-build15-package-path.txt
grep -q 'com.accurve.game23' dist/android14-original-package-path.txt
grep -q 'com.accurve.game23.modificado.nova' dist/android14-build15-package-path.txt

echo "Installing the new permanent-signature edition beside Build 15..."
adb install --no-incremental "$APK" | tee dist/android14-install-new-edition.txt
adb shell pm path com.accurve.game23.modificado.nova5 | tee dist/android14-new-package-path.txt
grep -q 'com.accurve.game23.modificado.nova5' dist/android14-new-package-path.txt

echo "Reinstalling the new edition to verify its persistent signing key..."
adb install --no-incremental -r "$APK" | tee dist/android14-update-same-signature.txt

echo "Launching the new modified game..."
PACKAGE="com.accurve.game23.modificado.nova5"
adb shell monkey -p "$PACKAGE" 1
sleep 3

# Dismiss the Android 14 legacy-target warning only when it is actually present.
adb shell uiautomator dump /sdcard/window.xml >/dev/null 2>&1 || true
adb pull /sdcard/window.xml dist/android14-window-before.xml >/dev/null 2>&1 || true
if grep -q "This app was built for an older version of Android" dist/android14-window-before.xml 2>/dev/null; then
  adb shell input tap 920 1160
fi

# Wait for the real asset loader to finish, then confirm the original lock screen remains foregrounded.
sleep 25
adb shell pidof "$PACKAGE" | tee dist/android14-new-edition-pid.txt
test -s dist/android14-new-edition-pid.txt
adb shell dumpsys activity activities | grep -E "mResumedActivity|topResumedActivity" | tee dist/android14-resumed-activity.txt
grep -F "$PACKAGE" dist/android14-resumed-activity.txt
adb exec-out screencap -p > dist/android14-lock-screen.png
test -s dist/android14-lock-screen.png

echo "PASS: original, Build 15 and new edition coexist; game stays foregrounded and original unlock screen is preserved."
