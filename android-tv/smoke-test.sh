#!/usr/bin/env bash
set -euo pipefail
mkdir -p android-tv/smoke-output
out=android-tv/smoke-output
pkg=org.libretv.localtv
cleanup() {
 adb logcat -d > "$out/logcat.txt" || true
 adb shell screencap -p /sdcard/libretv-smoke.png || true
 adb pull /sdcard/libretv-smoke.png "$out/screen.png" || true
 adb shell uiautomator dump /sdcard/libretv-ui.xml || true
 adb pull /sdcard/libretv-ui.xml "$out/ui.xml" || true
}
trap cleanup EXIT
apk=$(find android-tv/app/build/outputs/apk/debug -name '*.apk' | head -1)
adb install -r "$apk"
adb logcat -c
adb shell am start -W -n "$pkg/.MainActivity"
adb forward tcp:18080 tcp:18080
for i in $(seq 1 120); do
 if curl -fsS --max-time 2 http://127.0.0.1:18080/api/status > "$out/status.json"; then break; fi
 sleep 2
done
python3 - "$out/status.json" <<'PY'
import json,sys
data=json.load(open(sys.argv[1]))
assert data.get('version')=='2.24.1',data
print(data)
PY
curl -fsS --max-time 10 http://127.0.0.1:18080/ > "$out/home.html"
test -s "$out/home.html"
adb shell pidof "$pkg"
sleep 10
adb shell uiautomator dump /sdcard/libretv-ui.xml
adb pull /sdcard/libretv-ui.xml "$out/ui.xml"
grep -q 'android.webkit.WebView' "$out/ui.xml"
adb shell input keyevent KEYCODE_DPAD_DOWN
adb shell input keyevent KEYCODE_DPAD_UP
adb shell pidof "$pkg"
echo 'Emulator startup, local API, WebView presence and basic D-pad input passed'
