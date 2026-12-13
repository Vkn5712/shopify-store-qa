#!/usr/bin/env bash
# Runs inside android-emulator-runner, once the emulator has booted: starts Appium, runs the
# suite, stops Appium. One script, because the runner executes each line of `script:` separately.
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build/reports/appium
appium --log build/reports/appium/appium.log --log-level info --relaxed-security &
APPIUM=$!
trap 'kill $APPIUM 2>/dev/null || true' EXIT
for _ in $(seq 1 60); do
  curl -fsS http://127.0.0.1:4723/status >/dev/null 2>&1 && break
  sleep 1
done
adb devices
./gradlew --no-daemon test -PappPath="$PWD/apps/mda.apk"
