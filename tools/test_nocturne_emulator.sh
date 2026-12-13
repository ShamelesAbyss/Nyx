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

# Offline generation in the real ARM64 JNI library under emulator translation.
# Network is used only to stage a public checksum-pinned fixture, never inference.
model="${RUNNER_TEMP:?}/singularity-real.gguf"
curl --fail --silent --show-error --location --retry 1 --max-time 120 \
  --max-filesize 105454432 --proto '=https' --proto-redir '=https' \
  'https://huggingface.co/bartowski/SmolLM2-135M-Instruct-GGUF/resolve/09816acd5d99df7be770d85ea30822623dab342c/SmolLM2-135M-Instruct-Q4_K_M.gguf?download=true' -o "$model"
printf '%s  %s\n' 2e8040ceae7815abe0dcb3540b9995eaa1fa0d2ca9e797d0a635ae4433c68c2d "$model" | sha256sum -c --strict
adb exec-in run-as com.nyx.ai tee files/singularity-real.gguf < "$model" > /dev/null
adb shell svc wifi disable
adb shell svc data disable
adb shell am instrument -w -r \
  -e class com.nyx.ai.nativeinference.NativeRealModelTest,com.nyx.ai.nativeinference.NativeBedrockRepositoryRecoveryTest,com.nyx.ai.nativeinference.NativeModelRepositoryTest \
  -e modelPath /data/user/0/com.nyx.ai/files/singularity-real.gguf \
  com.nyx.ai.test/androidx.test.runner.AndroidJUnitRunner | tee "$out/real-model-instrumentation.txt"
grep -Eq '^OK \([1-9][0-9]* tests?\)' "$out/real-model-instrumentation.txt"
if grep -Eq 'FAILURES!!!|INSTRUMENTATION_FAILED' "$out/real-model-instrumentation.txt"; then exit 1; fi
adb exec-out run-as com.nyx.ai rm files/singularity-real.gguf
rm -f -- "$model"
