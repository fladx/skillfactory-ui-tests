#!/usr/bin/env bash
set -Eeuo pipefail
cd "$(dirname "$0")/.."

export APPIUM_URL="${APPIUM_URL:-http://127.0.0.1:4723}"
: "${WIKIPEDIA_APK:?Set WIKIPEDIA_APK to the official Wikipedia APK path}"
mkdir -p mobile/target/diagnostics

printf 'Android boot state: '
adb shell getprop sys.boot_completed | tr -d '\r' | grep -x 1
adb devices -l
printf '\nInstalling pinned Wikipedia APK\n'
adb install -r "$WIKIPEDIA_APK"
adb shell pm path org.wikipedia | grep '^package:'

appium --address 127.0.0.1 --port 4723 --log-no-colors > mobile/target/diagnostics/appium.log 2>&1 &
appium_pid=$!
cleanup() {
    adb logcat -d -t 1500 > mobile/target/diagnostics/logcat.txt 2>&1 || true
    kill "$appium_pid" 2>/dev/null || true
}
trap cleanup EXIT
for attempt in {1..30}; do
    if curl --silent --fail --max-time 2 "$APPIUM_URL/status" >/dev/null; then break; fi
    kill -0 "$appium_pid" 2>/dev/null || { cat mobile/target/diagnostics/appium.log >&2; exit 1; }
    sleep 1
done
curl --silent --show-error --fail --max-time 5 "$APPIUM_URL/status"
printf '\nStarting Appium smoke scenario\n'
mvn -B -f mobile/pom.xml -Dtest=WikipediaAndroidTest#searchOpensExactArticle test
printf '\nRunning the whole mobile suite\n'
mvn -B -f mobile/pom.xml test
