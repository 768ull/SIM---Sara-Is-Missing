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

echo "Installing the modified Build 15 APK as the starting installed version..."
adb install work/build15/Sara-Is-Missing-modificado.apk | tee dist/android14-install-modified.txt

adb shell pm path com.accurve.game23 | tee dist/android14-original-package-path.txt
adb shell pm path com.accurve.game23.modificado.nova | tee dist/android14-modified-package-path.txt
grep -q 'com.accurve.game23' dist/android14-original-package-path.txt
grep -q 'com.accurve.game23.modificado.nova' dist/android14-modified-package-path.txt

echo "Updating the installed Build 15 app with the new APK (same package and signer required)..."
adb install -r "$APK" | tee dist/android14-update-same-signature.txt

echo "Launching the updated modified game..."
adb shell monkey -p com.accurve.game23.modificado.nova 1
sleep 12
adb exec-out screencap -p > dist/android14-home-screen.png
test -s dist/android14-home-screen.png
adb shell pidof com.accurve.game23.modificado.nova | tee dist/android14-modified-pid.txt
test -s dist/android14-modified-pid.txt

echo "PASS: original and Build 15 modified app coexist; Build 15 was updated with the same package and certificate."
