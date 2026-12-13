#!/usr/bin/env bash
# Paired control/candidate using identical pinned llama.cpp, compiler and fixture.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
[[ $# == 3 ]] || { echo 'usage: benchmark_singularity_host.sh BUILD_DIR OUTPUT_DIR PINNED_MODEL' >&2; exit 2; }
build="$(realpath "$1")"
mkdir -p "$2"
out="$(realpath "$2")"
model="$(realpath "$3")"
sha=2e8040ceae7815abe0dcb3540b9995eaa1fa0d2ca9e797d0a635ae4433c68c2d
[[ "$(sha256sum < "$model" | cut -d' ' -f1)" == "$sha" ]] || exit 1
control=633ba94e6152692829474fb7b8a971a735306b9b
tmp="$(mktemp -d)"
trap 'rm -rf -- "$tmp"' EXIT
git -C "$ROOT" show "$control:app/src/main/cpp/nyx_session.cpp" > "$tmp/control-session.cpp"
# Only the app-owned Session source changes. The numerical kernels are identical.
for variant in control candidate; do
    source="$ROOT/app/src/main/cpp/nyx_session.cpp"
    [[ "$variant" != control ]] || source="$tmp/control-session.cpp"
    cmake -S "$ROOT/app/src/main/cpp" -B "$build" -DCMAKE_BUILD_TYPE=Release \
        -DNYX_BUILD_HOST_TEST=ON -DNYX_BENCHMARK_SESSION_SOURCE="$source" > "$out/$variant-configure.log" 2>&1
    cmake --build "$build" --target nyx_singularity_benchmark -j 2 > "$out/$variant-build.log" 2>&1
    timeout -k 10s 120s "$build/nyx_singularity_benchmark" "$model" > "$out/$variant.jsonl" 2> "$out/$variant-runtime.log"
done
python3 "$ROOT/tools/summarize_singularity_benchmark.py" "$out" "$control" "$(git -C "$ROOT" rev-parse HEAD)" "$sha"
