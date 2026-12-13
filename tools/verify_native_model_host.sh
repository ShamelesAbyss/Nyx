#!/usr/bin/env bash
# Execute app-owned JNI and C++ with the same SHA-256-pinned, openly licensed GGUF.
# Host CPU evidence only. Never reads signing material, packages an APK, or bundles model weights.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
usage() {
    echo "usage: $0 EVIDENCE_DIR (--download-pinned-model | --model PINNED_GGUF)" >&2
    exit 2
}
(( $# >= 2 )) || usage
mkdir -p "$1"
OUT="$(cd "$1" && pwd)"
case "$2" in
    --download-pinned-model) [[ $# == 2 ]] || usage ;;
    --model) [[ $# == 3 ]] || usage ;;
    *) usage ;;
esac
rm -f -- "$OUT/verification.txt"

[[ "$(uname -s)/$(uname -m)" == Linux/x86_64 ]] || {
    echo "This verification gate is for a Linux x86-64 CPU host." >&2; exit 1;
}
: "${JAVA_HOME:?Set JAVA_HOME to a JDK with JNI headers and JVM libraries}"
: "${NYX_KOTLINC:?Set NYX_KOTLINC to the NYX Kotlin 2.2.10 test compiler}"
[[ -x "$NYX_KOTLINC" ]] || { echo "Compiler not executable: $NYX_KOTLINC" >&2; exit 1; }
[[ "$JAVA_HOME" == /* ]] || { echo "JAVA_HOME must be absolute." >&2; exit 1; }
jobs="${NYX_NATIVE_BUILD_JOBS:-2}"
[[ "$jobs" =~ ^[1-8]$ ]] || { echo "Use 1..8 native build jobs." >&2; exit 1; }
cmake_bin="${NYX_CMAKE:-cmake}"
compiler_version="$("$NYX_KOTLINC" -version 2>&1)"
[[ "$compiler_version" == *'kotlinc-jvm 2.2.10 '* ]] || { echo "$compiler_version" >&2; exit 1; }

tmp="$(mktemp -d "${TMPDIR:-/tmp}/nyx-host-gguf.XXXXXXXX")"
trap 'rm -rf -- "$tmp"' EXIT

model_revision=09816acd5d99df7be770d85ea30822623dab342c
model_name=SmolLM2-135M-Instruct-Q4_K_M.gguf
model_size=105454432
model_sha=2e8040ceae7815abe0dcb3540b9995eaa1fa0d2ca9e797d0a635ae4433c68c2d
model_url="https://huggingface.co/bartowski/SmolLM2-135M-Instruct-GGUF/resolve/$model_revision/$model_name?download=true"
if [[ "$2" == --model ]]; then
    [[ -f "$3" ]] || { echo "Pinned model file not found." >&2; exit 1; }
    model="$(realpath -- "$3")"
else
    model="$tmp/$model_name"
    curl --fail --silent --show-error --location --retry 1 --connect-timeout 15 --max-time 120 \
        --max-filesize "$model_size" --proto '=https' --proto-redir '=https' "$model_url" -o "$model"
fi
verify_model() {
    [[ "$(stat -c '%s' -- "$model")" == "$model_size" ]] && \
        [[ "$(sha256sum < "$model" | cut -d' ' -f1)" == "$model_sha" ]] || {
        echo "GGUF byte size or SHA-256 does not match the pinned public test model." >&2; exit 1;
    }
}
verify_model

# Keep the host compilation to the production JNI boundary; no Android or network-provider stubs.
annotation="$tmp/annotation-jvm-1.9.1.jar"
curl --fail --silent --show-error --location --retry 1 --connect-timeout 15 --max-time 30 \
    --max-filesize 100000 --proto '=https' --proto-redir '=https' \
    'https://dl.google.com/dl/android/maven2/androidx/annotation/annotation-jvm/1.9.1/annotation-jvm-1.9.1.jar' \
    -o "$annotation"
printf '%s  %s\n' 1e343917ebf27ba96fe4dc52b1cad7fd32b738fbc6355bb6cd5b3b305d7212d0 "$annotation" | sha256sum -c --strict

native="$ROOT/app/src/main/java/com/nyx/ai/nativeinference"
host_test="$ROOT/app/src/test/java/com/nyx/ai/nativeinference/NativeHostJniSmoke.kt"
timeout -k 10s 120s "$NYX_KOTLINC" -jvm-target 17 -classpath "$annotation" -include-runtime \
    -d "$tmp/host-test.jar" "$native/GgufMetadata.kt" "$native/NativeBindings.kt" "$host_test" >"$OUT/kotlin.log" 2>&1
timeout -k 10s 120s "$cmake_bin" -S "$ROOT/app/src/main/cpp" -B "$OUT/build" \
    -DCMAKE_BUILD_TYPE=Release -DNYX_BUILD_HOST_TEST=ON >"$OUT/cmake-configure.log" 2>&1
timeout -k 10s 12m "$cmake_bin" --build "$OUT/build" --config Release \
    --target nyx_llama nyx_bedrock_real_smoke -j "$jobs" >"$OUT/cmake-build.log" 2>&1

# A host smoke test that merely skipped or produced partial output is not a pass.
timeout -k 10s 90s java -Djava.library.path="$OUT/build" -cp "$tmp/host-test.jar:$annotation" \
    com.nyx.ai.nativeinference.NativeHostJniSmoke "$model" >"$OUT/jni.log" 2>&1
for marker in REAL_JNI_PRE_CANCELLED_LOAD_OK REAL_JNI_GENERATION_OK REAL_JNI_CANCELLATION_OK \
    REAL_JNI_SESSION_REUSE_OK REAL_JNI_THREAD_RETUNING_OK REAL_JNI_CALLBACK_EXCEPTION_OK REAL_JNI_REJECTED_MODEL_ISOLATION_OK \
    REAL_JNI_MODEL_RELOAD_RECOVERY_OK REAL_JNI_SAFE_UNLOAD_OK; do
    grep -aEq "^${marker}([[:space:]]|$)" "$OUT/jni.log"
done
timeout -k 10s 90s "$OUT/build/nyx_bedrock_real_smoke" "$model" >"$OUT/context.log" 2>&1
grep -aEq '^REAL_BEDROCK_CPP_USABLE_CONTEXT_OK requested=513 allocated=768([[:space:]]|$)' "$OUT/context.log"
grep -aEq '^REAL_BEDROCK_CPP_POST_REJECTION_OK([[:space:]]|$)' "$OUT/context.log"
bash "$ROOT/tools/benchmark_singularity_host.sh" "$OUT/build" "$OUT/benchmark" "$model"
verify_model

{
    printf 'Scope: Linux x86-64 CPU host, not Android or GPU acceptance\n'
    printf 'Source HEAD: %s\n' "$(git -C "$ROOT" rev-parse HEAD)"
    if ! git -C "$ROOT" diff --quiet HEAD --; then printf 'Working tree: modified tracked files\n'; fi
    printf 'Model: %s (%s bytes, Apache-2.0)\nRevision: %s\nSHA-256: %s\n' \
        "$model_name" "$model_size" "$model_revision" "$model_sha"
    printf 'Host JNI library SHA-256: %s\n' "$(sha256sum < "$OUT/build/libnyx_llama.so" | cut -d' ' -f1)"
    grep -aE '^REAL_[A-Z_]+_OK([[:space:]]|$)' "$OUT/jni.log" "$OUT/context.log" | sed -e 's/^[^:]*://'
    printf 'RESULT: PASS\n'
} > "$tmp/verification.txt"
cp "$tmp/verification.txt" "$OUT/verification.txt"
cat "$OUT/verification.txt"
