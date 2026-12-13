# Building NYX 0.11.0 — Operation Singularity (development candidate)

Current source: `com.nyx.ai`, versionCode 29 / versionName 0.11.0. All toolchain,
SDK, ABI and page-alignment pins remain unchanged. Use the coordinated build below.
The explicitly authorized test APK uses `--ci-ephemeral-signer` and is retained by
the Singularity qualification workflow only after independent artifact gates.
It cannot upgrade PRISM. Production packaging/signing and publishing are separate
owner gates. Qualification status and limitations: [Singularity](docs/SINGULARITY.md).

## Preserved Nocturne qualification record

# Building NYX 0.10.0 — Operation Nocturne (qualification candidate)

Current source: `com.nyx.ai`, versionCode 28 / versionName 0.10.0, ARM64, compile/target API 37 and min API 26. Build with the pinned JDK 21, SDK, NDK and CMake as documented in [the build handoff](docs/CODEX_HANDOFF.md). Run `bash tools/build_release.sh --preflight`, then the coordinated build. The ordinary CI signer cannot produce a distribution candidate. The established signer, exact-APK device qualification and owner authorization remain required. See [Nocturne evidence and device checklist](docs/NOCTURNE.md).

## Published PRISM history

### Building NYX 0.9.3 — Project PRISM (published release)
Current source: `com.nyx.ai`, versionCode 27 / versionName 0.9.3. All SDK/native/toolchain pins remain unchanged. Use the existing coordinated clean build and integrity gates. `--ci-ephemeral-signer` permits verification only and cannot package distribution files; the established signer remains mandatory for an upgrade APK. Never distribute the locally generated key's APK. The final clean network-enabled build passed in **2m 15s** with **1,251 JVM tests across 137 suites, zero failures/errors/skips**; both APKs use the established signer and pass 16 KB alignment. Published as [GitHub release v0.9.3](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.3).

Run `python3 tools/check_prism_preservation.py`, `bash tools/prism_ui_host_tests.sh current NEW_OUTPUT_DIR` and `bash tools/console_ui_host_tests.sh current ANOTHER_NEW_OUTPUT_DIR` with ANDROID_HOME set. These opt-in runners temporarily generate isolated Robolectric tests, remove them on exit, and retain XML/screenshots. They do not change production dependencies or SDK policy. See [PRISM report](PRISM_IMPLEMENTATION_REPORT.md) for exact results, emulator acceptance and remaining physical-device gates. These commands do not publish or make an AAB.

For the permanent Codex/GitHub Actions handoff, use [AGENTS.md](AGENTS.md) and [docs/CODEX_HANDOFF.md](docs/CODEX_HANDOFF.md). The only publication path is the manual, protected `.github/workflows/release.yml` workflow; ordinary verification remains read-only. The release workflow requires `release` environment approval and the protected `NYX_KEYSTORE_BASE64` secret, and it uses the established signing certificate rather than an ephemeral CI identity.

## Historical build records

# Building NYX 0.9.2.1 — Project Relay Ownership Hotfix
Current source: `com.nyx.ai`, versionCode 26 / versionName 0.9.2.1. Toolchain and SDK/native pins below remain unchanged. Run one coordinated clean `testDebugUnitTest assembleDebug assembleDebugAndroidTest` build with a real Kotlin fixture compiler. The repository's `tools/build_release.sh` and `tools/check_release_integrity.py` use the v0.9.2.1 delivery names and identity. A newly generated debug key is build-only: public packaging must reject it because it differs from the established signer. Hosted CI may use `--ci-ephemeral-signer` for verification only. The final network-enabled clean build passed in **2m 31s** with **1,233 tests/136 suites, zero failures/errors/skips**, and assembled both APKs with the established signing certificate. See [TEST_RESULTS.md](TEST_RESULTS.md). See [patch report](V0921_IMPLEMENTATION_REPORT.md).

## Historical builds

## v0.9.2 — Project Relay (published release)
Current source: `com.nyx.ai`, versionCode 25 / versionName 0.9.2. Toolchain and SDK/native pins below remain unchanged. Run one coordinated clean `testDebugUnitTest assembleDebug assembleDebugAndroidTest` build with a real Kotlin fixture compiler. The repository's `tools/build_release.sh` and `tools/check_release_integrity.py` now use the v0.9.2 delivery names and identity. A newly generated debug key is build-only: public packaging must reject it because it differs from the established signer. Hosted CI may use `--ci-ephemeral-signer` for verification only. Clean host build passed in **2m 17s** and assembled both APKs with the established signing certificate. The final `NYX_REAL_NETWORK_TEST=1 --rerun-tasks` suite passed in **2m 03s** with **1,210 tests/135 suites, zero failures/errors/skips**. Published as [GitHub release v0.9.2](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.2). See [Relay report](V092_IMPLEMENTATION_REPORT.md).

# Building NYX 0.9.1 — Project Ignition (published release)

Current source: com.nyx.ai, versionCode 24 / versionName 0.9.1. Toolchain and SDK/native pins below remain unchanged. Run one coordinated clean testDebugUnitTest/assembleDebug/assembleDebugAndroidTest build with a real Kotlin fixture compiler. Use tools/build_release.sh and independent artifact/source gates. A newly generated debug key is build-only: public packaging must reject it because it differs from the established signer. Hosted CI may use --ci-ephemeral-signer for verification only. Final clean host build: 1,198 tests/133 suites, zero failures/errors/skips, both APKs assembled in 2m 50s with the established signing certificate. The exact-commit hosted verification passed; the signed APK, source archive and checksums are published in the v0.9.1 release. See [Ignition report](V091_IMPLEMENTATION_REPORT.md).

# Building NYX 0.9.0 — Project Bedrock candidate

## v0.9.0 Project Bedrock — unpublished candidate
Bedrock adds a default-off, original-project-bound development → selected-file flow through the existing engine, a structured terminal catalog with controlled environment/link guards, exact-request capability evidence and checkpoint-stable continuation IDs, mandatory process/artifact checks, conservative persistent-host token fencing, and stricter store/network/credential boundaries. Actual Linux host terminal (99) and production non-UI combined (11) regressions passed; Android/Room/Binder/provider acceptance and the final clean whole-app build remain separate pending gates. See [release notes](RELEASE_NOTES_v0.9.0.md), [implementation/evidence report](V090_IMPLEMENTATION_REPORT.md) and [security dispositions](BEDROCK_SECURITY_AUDIT.md).


Current source is package `com.nyx.ai`, versionCode 23 / versionName 0.9.0, minimum API 26, compile/target 37 and ARM64 only. The supported toolchain below is unchanged. Use `bash tools/build_release.sh --preflight` before one coordinated clean build, then the independent APK/source/checksum gates in [CI verification](docs/CI_VERIFICATION.md). Real `kotlinc` on PATH is mandatory for compiler acceptance. Deterministic provider fixtures are not real Ollama; instrumentation assembly is not device execution. Do not carry historical counts, timings or runtime claims into this candidate. GitHub-hosted CI, Android hardware acceptance and the candidate clean build remain unverified until actual evidence is recorded.

Candidate packaging after a successful parent-owned build uses `bash tools/build_release.sh --package /absolute/new/output-directory`, preserving the existing debug signer. It produces versioned APKs, a byte-compared current-working-tree source ZIP with `SOURCE-MANIFEST.sha256`, and a checksum manifest; it never publishes or makes an AAB. The old root NYX.apk/NYX-Source.zip are retired v0.2.0 files, not candidate outputs; their historical Git objects/releases remain accessible. Apache-2.0 and full third-party native notices are retained and explicitly shipped in `assets/third_party/`.

## v0.8.9 Project Workbench published release

Current source builds package com.nyx.ai, versionCode 22 / versionName 0.8.9, minimum API26 and compile/target37, ARM64 only. Use the existing clean command: `./gradlew --no-daemon clean testDebugUnitTest assembleDebug assembleDebugAndroidTest`. `NYX_REAL_NETWORK_TEST=1` enables separate public-URL host acceptance; without it these opt-in network tests skip. The host Kotlin compiler fixture needs a real kotlinc on PATH. Release artifacts are NYX-v0.8.9.apk, NYX-v0.8.9-androidTest.apk, NYX-Source-v0.8.9.zip and NYX-v0.8.9-SHA256SUMS.txt. Published on GitHub with the established debug signer; no AAB or Play publication. Historical release evidence below remains intact; final results are in [TEST_RESULTS.md](TEST_RESULTS.md).

### Source archive correspondence

The release source ZIP contains tracked application source, tests, documentation, branding, licenses, Gradle wrapper and repository metadata. It excludes Git/cache/build trees, machine-local configuration, signing material, model weights and historical root binary bundles (NYX.apk and NYX-Source.zip). Ignored upstream workspace/log helpers are omitted; the tracked upstream Keynote .key document is retained as documentation, not a signing key. Publication compares every ZIP member with the tagged tree and checks that omitted tracked paths match these documented exclusions. The checksum manifest covers the two APKs, final source ZIP and deterministic host acceptance ZIP; it does not hash itself.

## v0.8.8 Project Insight published release

VersionCode 21 / versionName 0.8.8, package com.nyx.ai. Clean `testDebugUnitTest assembleDebug assembleDebugAndroidTest` passed in 1m 36s: 934 tests across 96 classes, zero failures, zero errors, one environment-dependent skip (host Kotlin fixture without a real `kotlinc`). Instrumentation compiled, not run. APK SHA-256 `e43046bfec8341b6f0ce57df349c8e772797208f261b408279010230ddc0f4c6`; unchanged signer SHA-256 `aa188be93aff8afda48936af2ddc4ee3e9a02a0cc6b4607addb09c8dd3a6bb55`; 16 KB ZIP alignment passed. No AAB or Play publication. Release files are `NYX-v0.8.8.apk`, `NYX-v0.8.8-androidTest.apk`, `NYX-Source-v0.8.8.zip` and `NYX-v0.8.8-SHA256SUMS.txt`. Historical instructions below are preserved.

## v0.8.7 Project Breakthrough published release

VersionCode 20/versionName 0.8.7, package com.nyx.ai. Clean testDebugUnitTest assembleDebug assembleDebugAndroidTest passed in 1m 48s:909 tests across 92 classes,zero failures/errors/skips. Host Kotlin fixture needs kotlinc on PATH; this run used a temporary wrapper over cached compiler jars outside the candidate. Instrumentation compiled, not run. Artifact identity/signature and16 KB alignment passed; no AAB or Play publication. Release files are NYX-v0.8.7.apk, NYX-v0.8.7-androidTest.apk, NYX-Source-v0.8.7.zip and NYX-v0.8.7-SHA256SUMS.txt. Historical/public instructions below are preserved.

## v0.8.6 Project Ignition — historical unpublished build, included in v0.8.7

Build identity: com.nyx.ai, versionCode 19, versionName 0.8.6; compile/target 37, minSdk 26, arm64-v8a. The local candidate passed clean testDebugUnitTest assembleDebug assembleDebugAndroidTest in 1m 40s: 833 tests across 82 classes, no failures/errors/skips. The Kotlin-host fixture requires kotlinc on PATH and skips when unavailable; this verified run supplied the cached Kotlin compiler through a temporary external wrapper, not a bundled app dependency. Instrumentation was not executed. No push/tag/release or AAB.

The installed build/test toolchain and setup below are retained. The official download links below still point to historical public releases; the candidate files are delivered separately as NYX-v0.8.6.apk, NYX-v0.8.6-androidTest.apk, NYX-Source-v0.8.6.zip and NYX-v0.8.6-SHA256SUMS.txt.

Package identity: `com.nyx.ai`, versionCode **18**, versionName **0.8.5**. The published release passed `./gradlew --no-daemon clean testDebugUnitTest assembleDebug assembleDebugAndroidTest`: **731 JVM tests** pass across 70 classes, the ARM64 debug APK builds, and the instrumentation-test APK compiles. The APK is debug-signed, not a production Play build. No Android device was attached to the build environment. Native inference, the Sovereign execution loop, calibration, KV reuse, and Termux/PRoot runtime remain device-validation items.
## v0.8.5 release artifacts

The official [NYX v0.8.5 — Project Sovereign release](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.8.5) includes `NYX-v0.8.5.apk`, `NYX-v0.8.5-androidTest.apk`, `NYX-Source-v0.8.5.zip`, and `NYX-v0.8.5-SHA256SUMS.txt`. Verify them with `sha256sum -c NYX-v0.8.5-SHA256SUMS.txt`. The primary APK SHA-256 is `024c5fa4ab91a7d28b19f8fe22c362766109470e72a615a82f81501a1d8aa456`; the instrumentation APK SHA-256 is `5454b3e6d8f33b86a07d30ea5b3b4f50a63ec26e3feba371a98805cdb5f022b3`; the source archive SHA-256 is recorded in the sidecar manifest. The established debug signer SHA-256 remains `aa188be93aff8afda48936af2ddc4ee3e9a02a0cc6b4607addb09c8dd3a6bb55`. Instrumentation was compiled but not executed. No AAB or Google Play submission was produced.

## v0.8.4 release artifacts (previous release)
The official [NYX v0.8.4 — Project Endurance release](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.8.4) includes `NYX-v0.8.4.apk`, `NYX-v0.8.4-androidTest.apk`, `NYX-Source-v0.8.4.zip`, and `NYX-v0.8.4-SHA256SUMS.txt`. Verify them with `sha256sum -c NYX-v0.8.4-SHA256SUMS.txt`. The primary APK SHA-256 is `65a415a2e57d72575fd858d428e997db7b6377e10a3c8e9b701102285e025dce`; the instrumentation APK SHA-256 is `5454b3e6d8f33b86a07d30ea5b3b4f50a63ec26e3feba371a98805cdb5f022b3`. The established debug signer SHA-256 remains `aa188be93aff8afda48936af2ddc4ee3e9a02a0cc6b4607addb09c8dd3a6bb55`. Instrumentation was compiled but not executed. No AAB or Google Play submission was produced.
## v0.8.3 release artifacts (previous release)

The official [NYX v0.8.3 — Project Mission Control release](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.8.3) includes the ARM64 primary installation APK, compiled instrumentation APK, clean source archive, and SHA-256 manifest. Download the assets from that page and verify the APKs and source archive with `sha256sum -c NYX-v0.8.3-SHA256SUMS.txt`. The APK is debug-signed, not production/Play-signed; instrumentation was compiled but not executed, and physical-device behavior remains unverified. No AAB or Google Play submission was produced.

## Requirements

- JDK 17 or newer and the included **Gradle 9.3.1** wrapper. The local environment uses JDK 21; Java/Kotlin bytecode targets 17.
- **Android Gradle Plugin 9.1.1**, AGP built-in Kotlin **2.2.10**, Compose compiler plugin **2.2.10**, **KSP 2.3.6**, and **Room 2.8.5** (runtime, KTX, and compiler).
- Android SDK **Platform 37.0** (`platforms;android-37.0`) and the app's selected **Build Tools 36.0.0**.
- **NDK 28.2.13676358**, **CMake 3.22.1**, and Python 3 for the pre-build SDK-policy guard.
- Network access on first setup for SDK/Gradle/Maven dependencies. llama.cpp is vendored, and the configured native build needs no source download. Model weights are neither build dependencies nor APK assets.

The earlier KSP 2.2-era/Room 2.6.1 combination produced compilation errors in integration testing and was replaced with the pins above. Do not restore it based on an older compatibility-floor example. The standalone Android Kotlin plugin and obsolete `android.kotlinOptions` are removed; no Kotlin/new-DSL suppression flags remain. Compose **compiler** 2.2.10 is not the Compose runtime/BOM version.

For SDK catalog/package-name details and device policy, see [Android compatibility](docs/ANDROID_COMPATIBILITY.md#installed-sdk-package-evidence). The current catalog uses the suffixed `platforms;android-37.0`, not `platforms;android-37`; package-name failure is not evidence that API 37 is unavailable. SDK setup, when explicitly needed:

```bash
SDK_ROOT="$HOME/Android/Sdk"
SDKMANAGER="$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager"
"$SDKMANAGER" --sdk_root="$SDK_ROOT" --list
"$SDKMANAGER" --sdk_root="$SDK_ROOT" \
  'platforms;android-37.0' 'build-tools;36.0.0' \
  'ndk;28.2.13676358' 'cmake;3.22.1'
export ANDROID_HOME="$SDK_ROOT"
```

The wrapper pins the Gradle distribution SHA-256. Native source is pinned to llama.cpp commit `09338b85e8b230742fa56f93a1d9f0bf006ca2d3`; source archive SHA-256 and retained upstream licenses are recorded in [UPSTREAM.md](app/src/main/cpp/UPSTREAM.md). These inputs support reproduction; they are not a claim that different hosts/signing keys yield byte-identical APKs.

## Build and install the debug APK

From the project root, run one coordinated build rather than simultaneous Gradle invocations:

```bash
python3 tools/check_sdk_policy.py
python3 tools/check_sdk_policy.py --self-test
./gradlew --no-daemon testDebugUnitTest assembleDebug assembleDebugAndroidTest
# Only when you explicitly choose to install on a connected ARM64 device:
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Candidate package identity: `com.nyx.ai`; versionCode 23/versionName 0.9.0; min API 26; compile/target API 37. The configured production ABI is **`arm64-v8a`**, not x86/x86_64. A separate host x86_64 JNI test does not add an Android ABI. Native target `nyx_llama` uses C++17 and `c++_shared`, with baseline ARM64 NEON rather than host-specific optional ISA flags; CPU execution only, without GPU/NPU backends. The Android Debug CMake configuration uses **`-O2 -g`**; inspect the produced candidate rather than treating that configuration as Android runtime evidence.

Debug builds use the local Android debug signing identity, not a Play/store release key. Android only permits an in-place update when signing identities match. If the key differs, uninstalling first may remove app-private chat, memory, settings, and imported GGUF copies; preserve the prior key and back up user data first. `assembleRelease` alone is not a production-signed release. Keep all signing secrets outside source archives.

## Historical v0.8.5 automated checks and verification boundary

- The v0.8.5 clean Gradle run completed with `BUILD SUCCESSFUL in 1m 21s`: **731 JVM tests, zero failures, zero errors, and zero skips** across 70 classes. `assembleDebugAndroidTest` compiled the instrumentation APK; no instrumentation test was executed.
- Project Sovereign's adaptive budgets, working state, tool scoping, false-success guard, and bounded repairs preserve the existing autonomy policy, workspace grants, command authority, checkpoints, and resume confirmations. No policy boundary was removed.
- The published debug APK is `com.nyx.ai`, versionCode 18/versionName 0.8.5, min API 26, compile/target API 37, `arm64-v8a` only. Its SHA-256 and the established debug signing certificate are in [TEST_RESULTS.md](TEST_RESULTS.md). APK 16 KB ZIP alignment passed on the produced artifact.
- No Android device was attached to the build environment and `adb` is unavailable. The release owner reports that the Performance dashboard rendered on a Pixel 10 Pro Fold; native inference, calibration, KV reuse, Mission Control rendering, Termux/PRoot runtime, package installation, and resumed objective behavior remain device checks.
- The earlier host x86_64 JNI/model run and standalone ARM64 cross-compilation recorded in [TEST_RESULTS.md](TEST_RESULTS.md) are historical host evidence, not an Android runtime pass or proof that this release was tested on a phone.
- Existing compiler warnings are the Compose `Divider` deprecation and Room migration parameter-name notices; no compile errors occurred.

## Explicit native device procedure

Use a trusted, licensed instruct/chat GGUF with a supported architecture and default template. Import it through **Models → Import GGUF**, record the exact model hash and device/OS/page size, and verify select/load, real streaming, stop/cancel, session reuse, unload, and private-copy deletion. Exercise a refused oversized load and foreground/background interruption without disabling platform memory limits. See the [native test procedure](docs/NATIVE_INFERENCE.md#reproducible-verification) and [Android memory guidance](docs/ANDROID_COMPATIBILITY.md#memory-admission-and-post-exit-diagnostics).

To run only the opt-in real-model instrumentation test, replace the example path with the actual app-readable imported path:

```bash
adb shell am instrument -w \
  -e class com.nyx.ai.nativeinference.NativeRealModelTest \
  -e modelPath /data/user/0/com.nyx.ai/files/models/your-imported-model.gguf \
  com.nyx.ai.test/androidx.test.runner.AndroidJUnitRunner
```

A missing model argument is an explicit assumption skip; an invalid supplied path is a failure. Do not count either as successful native inference.

## Native packaging and 16 KB checks

The configured NDK/linker produces 16 KB ELF alignment, and AGP uses uncompressed native packaging (`useLegacyPackaging = false`). Check the **produced APK**, including every `.so` and `libc++_shared.so`, rather than inferring success from configuration:

```bash
"$ANDROID_HOME/build-tools/36.0.0/zipalign" -v -c -P 16 4 \
  app/build/outputs/apk/debug/app-debug.apk
```

Extract its libraries and inspect each with the NDK `llvm-objdump -p`; `LOAD` alignment must be at least `2**14`. See [16 KB packaging/device guidance](docs/ANDROID_COMPATIBILITY.md#16-kb-native-packaging-and-validation). APK/ELF alignment is not a real 16 KB device-runtime pass.

## Historical v0.8.2 release artifacts and source archive

The reproducible packaging script in `/home/ubuntu/package_nyx_v082.sh` copies the built ARM64 debug APK and compiled instrumentation APK, creates a clean source ZIP, and writes SHA-256 checksums. Verify with:

```bash
cd /home/ubuntu
bash package_nyx_v082.sh
sha256sum -c NYX-v0.8.2-SHA256SUMS.txt
```

The source archive must retain the Gradle wrapper, build files, app sources/tests, documentation, `.gitattributes`, `LICENSE`, full vendored llama.cpp source, and upstream/third-party licenses. It excludes model weights, generated build/native/cache directories, local SDK configuration, IDE/temp files, secrets/credentials, and signing keys. `.gitattributes` classifies `app/src/main/cpp/llama.cpp/` as vendored without changing or stripping those sources.

The APK, instrumentation APK, source archive, and checksum manifest are attached to the public v0.8.2 GitHub release. No AAB or Google Play submission was produced. The instrumentation APK was assembled but not executed; physical-device behavior remains unverified.
