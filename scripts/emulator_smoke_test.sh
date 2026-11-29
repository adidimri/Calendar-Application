#!/usr/bin/env bash
# Installs the debug APK on a running emulator, launches it, and fails if the app crashes
# or the main screen is not shown. Used by the "Android 9 emulator" CI job.
set -euo pipefail

PACKAGE=com.adidimri.momentum
APK=app/build/outputs/apk/debug/app-debug.apk
OUT=emulator-output
mkdir -p "$OUT"

adb install -r "$APK"
adb logcat -c
adb shell am start -W -n "$PACKAGE/.ui.main.MainActivity"
sleep 8

# Exercise the main flow: tap "+" (bottom-end FAB) to add a task.
adb shell input keyevent KEYCODE_WAKEUP || true
read -r WIDTH HEIGHT < <(adb shell wm size | sed -E 's/.*: ([0-9]+)x([0-9]+).*/\1 \2/')
adb shell input tap $((WIDTH - WIDTH / 8)) $((HEIGHT - HEIGHT / 12))
sleep 3

adb exec-out screencap -p > "$OUT/android9-main-screen.png"
adb logcat -d > "$OUT/logcat.txt"

if grep -q "Process: $PACKAGE, PID" "$OUT/logcat.txt"; then
  echo "App crashed on the emulator:"
  grep -A 30 "FATAL EXCEPTION" "$OUT/logcat.txt" || true
  exit 1
fi

if ! adb shell dumpsys activity activities | grep -E "(mResumedActivity|topResumedActivity).*$PACKAGE/.ui.main.MainActivity"; then
  echo "MainActivity is not in the foreground"
  exit 1
fi

echo "App launched and ran without crashing."
