# NYX v0.11.0 — Operation Singularity candidate

Development versionCode 29, com.nyx.ai, API 26+, ARM64. Not published.

Implemented: resident CPU thread retuning without weight/context reload;
fail-closed cancellation/allocation recovery; cancellation-aware monotonic
calibration budget; real-GGUF JNI retuning replay and paired host benchmark.
The benchmark reports raw observations and definitions, without prompt content.

CPU numerical kernels, upstream pin, FP16 KV, 256/128 batching, disabled flash
attention and optional accelerators remain unchanged pending qualification.
Native tool capability remains false. No physical ARM64/GPU speedup is claimed.

CI test APKs use a disposable signer, cannot upgrade PRISM, and are for an emulator
or separate test device. No production signing material is accessed. The protected
release workflow is unchanged. See docs/SINGULARITY.md for evidence and deferrals.
