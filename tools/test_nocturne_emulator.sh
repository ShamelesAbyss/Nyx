#!/usr/bin/env bash
# Run only on a disposable GitHub Android emulator; no signing secrets or user data.
set -euo pipefail
out=verification-output/emulator
mkdir -p "$out"
test "$GITHUB_ACTIONS" = true
adb get-state | grep -Fxq device
adb shell getprop ro.kernel.qemu | tr -d '\r' | grep -Fxq 1
adb shell getprop >"$out/emulator-properties.txt"
trap 'adb logcat -b crash -d >"$out/crash-log.txt" || true' EXIT
adb shell getprop ro.product.cpu.abilist | grep -Fq arm64-v8a
adb shell am wait-for-broadcast-idle
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb shell settings put global hide_error_dialogs 1
adb shell wm size 360x640
adb shell wm density 160
adb install app/build/outputs/apk/release/nyx-owner-release.apk
adb shell am start -W -n com.nyx.ai/.MainActivity | tee "$out/release-start.txt"
grep -Fq 'Status: ok' "$out/release-start.txt"
adb shell pidof com.nyx.ai
adb shell uiautomator dump /sdcard/nyx-nocturne.xml
adb exec-out cat /sdcard/nyx-nocturne.xml >"$out/release-ui.xml"
grep -Fq 'package="com.nyx.ai"' "$out/release-ui.xml"
adb exec-out screencap -p >"$out/release-screen.png"
adb uninstall com.nyx.ai
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
class=com.nyx.ai.ui.prism.PrismFoldViewportInstrumentedTest,com.nyx.ai.ui.prism.PrismScreensInstrumentedTest
adb shell am instrument -w -r -e class "$class" com.nyx.ai.test/androidx.test.runner.AndroidJUnitRunner | tee "$out/instrumentation.txt"
grep -Eq '^OK \([1-9][0-9]* tests?\)' "$out/instrumentation.txt"
if grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED' "$out/instrumentation.txt"; then exit 1; fi
