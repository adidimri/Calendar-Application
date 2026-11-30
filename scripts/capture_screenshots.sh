#!/usr/bin/env bash
# Captures the README screenshots and docs/demo.gif from the app running on a real
# emulator or device, with a month of seeded demo history.
#
# Needs: adb with the target device connected, python3, ffmpeg, and the debug APK:
#   ./gradlew :app:assembleDebug
#   scripts/capture_screenshots.sh            # SERIAL=<adb serial> to pick a device
#
# The app's data on the device is replaced with demo data. Use an emulator, not your phone.
set -euo pipefail
export MSYS_NO_PATHCONV=1   # Git Bash on Windows: don't rewrite /sdcard/... paths

ROOT="$(cd "$(dirname "$0")/.." && (pwd -W 2>/dev/null || pwd))"
OUT="$ROOT/docs/screenshots"
WORK="$ROOT/build/capture"
APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"
SERIAL="${SERIAL:-emulator-5554}"
PKG=com.adidimri.momentum
E="adb -s $SERIAL"
mkdir -p "$OUT" "$WORK"
PY=$(for p in python3 python; do "$p" -c "import sys" >/dev/null 2>&1 && { echo "$p"; break; }; done)
[ -n "$PY" ] || { echo "python3 not found" >&2; exit 1; }

# region Helpers

dump() {
  $E shell uiautomator dump /sdcard/ui.xml >/dev/null
  $E pull /sdcard/ui.xml "$WORK/ui.xml" >/dev/null 2>&1
}

pos() {   "$PY" "$ROOT/scripts/ui_find.py" "$WORK/ui.xml" "$1" "$2"; }   # pos id|text|desc VALUE -> "x y"

press() { $E shell input tap $1; sleep "${2:-1.2}"; }   # press "x y" [seconds to wait]

tap() { dump; press "$(pos "$1" "$2")" "${3:-1.2}"; }  # tap id|text|desc VALUE [seconds]

type_text() { $E shell input text "${1// /%s}"; sleep 0.8; }

shot() { $E exec-out screencap -p > "$OUT/$1.png"; echo "  $1.png"; }

clean_status_bar() {
  $E shell settings put global sysui_demo_allowed 1
  local demo="am broadcast -a com.android.systemui.demo -e command"
  $E shell "$demo enter" >/dev/null
  $E shell "$demo clock -e hhmm 0900" >/dev/null
  $E shell "$demo battery -e level 100 -e plugged false" >/dev/null
  $E shell "$demo network -e wifi show -e level 4 -e fully true" >/dev/null
  $E shell "$demo network -e mobile hide" >/dev/null
  $E shell "$demo notifications -e visible false" >/dev/null
}

# launch en|he light|dark DB: fresh start with the given language, theme and data
launch() {
  local locale=en-US night=1
  [ "$1" = he ] && locale=iw-IL
  [ "$2" = dark ] && night=2   # AppCompatDelegate.MODE_NIGHT_NO / MODE_NIGHT_YES
  $E shell am force-stop $PKG
  $E shell cmd locale set-app-locales $PKG --locales $locale
  $E push "$3" /data/local/tmp/momentum.db >/dev/null 2>&1
  $E shell "run-as $PKG sh -c 'mkdir -p databases shared_prefs \
    && rm -f databases/momentum.db* \
    && cp /data/local/tmp/momentum.db databases/momentum.db \
    && echo \"<map><int name=\\\"night_mode\\\" value=\\\"$night\\\" /></map>\" > shared_prefs/settings.xml'"
  $E shell am start -W -n $PKG/.ui.main.MainActivity >/dev/null
  sleep 2
}

# endregion

echo "Preparing $SERIAL"
$E install -r "$APK" >/dev/null
$E shell input keyevent KEYCODE_WAKEUP
$E shell wm dismiss-keyguard 2>/dev/null || true
clean_status_bar
TODAY=$($E shell date +%F | tr -d '\r')
for lang in en he; do
  "$PY" "$ROOT/scripts/seed_demo_db.py" "$WORK/$lang.db" $lang "$TODAY" 1 >/dev/null
done
"$PY" "$ROOT/scripts/seed_demo_db.py" "$WORK/demo.db" en "$TODAY" 0 >/dev/null

echo "Screenshots"
for theme in light dark; do
  suffix=""; [ $theme = dark ] && suffix="_dark"

  launch en $theme "$WORK/en.db";  shot "main_en$suffix"
  tap id task_score 2;             shot "edit_score_en$suffix"
  launch he $theme "$WORK/he.db";  shot "main_he$suffix"
done
launch en light "$WORK/en.db"; tap id rightButton 1.5; shot future_day_en
launch en light "$WORK/en.db"; tap desc "More options" 1.2; shot menu_en

echo "Demo recording"
launch en light "$WORK/demo.db"
DAY_BAD=$("$PY" -c "import datetime;print((datetime.date.fromisoformat('$TODAY')-datetime.timedelta(days=10)).day)")
DAY_GOOD=$("$PY" -c "import datetime;print((datetime.date.fromisoformat('$TODAY')-datetime.timedelta(days=17)).day)")
DAY_TODAY=$("$PY" -c "import datetime;print(datetime.date.fromisoformat('$TODAY').day)")
# A uiautomator dump takes ~2 s, so look positions up once instead of before every tap.
dump
BAD=$(pos text "$DAY_BAD"); GOOD=$(pos text "$DAY_GOOD"); TODAY_CELL=$(pos text "$DAY_TODAY")
FAB=$(pos id fab_add_task); MENU=$(pos desc "More options")

$E shell rm -f /sdcard/demo.mp4
$E shell screenrecord --bit-rate 8000000 --size 720x1600 /sdcard/demo.mp4 &
RECORDER=$!
sleep 2.5
press "$BAD" 1.8                 # a rough day
press "$GOOD" 1.8                # a good one
press "$TODAY_CELL" 1.5          # back to today
press "$FAB" 1.5                 # add a task
dump; NAME=$(pos id task_name); SCORE=$(pos id task_score)
press "$NAME" 1.2
dump; SAVE=$(pos text Save)
type_text "Morning run"; press "$SAVE" 1.5
press "$SCORE" 1.2; type_text 6; press "$SAVE" 2.5   # the calendar turns green
press "$MENU" 1.2
dump; DARK=$(pos text "Dark mode")
press "$DARK" 3                  # cross-fade to dark mode
press "$BAD" 2; press "$TODAY_CELL" 2.5
$E shell pkill -INT screenrecord || true
wait $RECORDER 2>/dev/null || true
sleep 2
$E pull /sdcard/demo.mp4 "$WORK/demo.mp4" >/dev/null 2>&1

echo "GIF"
ffmpeg -loglevel error -y -i "$WORK/demo.mp4" \
  -vf "fps=12,scale=360:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=128:stats_mode=diff[p];[b][p]paletteuse=dither=bayer:bayer_scale=4:diff_mode=rectangle" \
  -loop 0 "$ROOT/docs/demo.gif"
echo "  docs/demo.gif ($(du -k "$ROOT/docs/demo.gif" | cut -f1) KB)"
