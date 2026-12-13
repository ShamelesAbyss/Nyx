package com.nyx.ai.performance

import org.json.JSONArray
import org.json.JSONObject

/** Explicit export allowlist: never serialize modelPath, deviceFingerprint, prompts or output. */
object CalibrationReport {
    fun json(result: CalibrationResult): String = JSONObject().apply {
        put("schemaVersion", 1)
        put("suite", "native-warm-prefix-calibration-v1")
        put("scope", "Android CPU runtime; physical versus emulator must be recorded separately")
        put("modelSha256", result.modelSha256 ?: JSONObject.NULL)
        put("modelBytes", result.modelSizeBytes)
        put("appVersion", result.runtimeVersion)
        put("engineCommit", "09338b85e8b230742fa56f93a1d9f0bf006ca2d3")
        put("backend", "CPU")
        put("requestedContext", result.contextLength.takeIf { it > 0 } ?: JSONObject.NULL)
        put("kvPrecision", "f16")
        put("batch", 256); put("microbatch", 128)
        put("temperature", 0); put("seed", 42)
        put("maxOutputTokens", CalibrationPlanner.MAX_OUTPUT_TOKENS)
        put("warmupsPerConfiguration", 1)
        put("sampleCount", result.samples.size)
        put("thermalStatusAtEnd", result.thermalStatus)
        put("batteryPercentAtEnd", result.batteryPercent)
        put("chargingAtEnd", result.charging)
        put("degraded", result.degraded)
        put("definitions", JSONObject().apply {
            put("tokensPerSecond", "Generated tokens / whole generation wall time, including template/tokenization/prefill; warm exact-prefix reuse possible")
            put("ttftMillis", "Generation entry through first decoded nonempty UTF-8 callback")
            put("processPssKb", "Android Debug.getPss observation after each trial; not peak and not model allocation")
            put("loadMillis", "Setup or thread-policy update wall time; not a cold model load")
        })
        put("unmeasured", JSONArray(listOf("peak memory", "energy", "decode-only throughput", "prefill-only throughput", "GPU", "tail latency")))
        put("samples", JSONArray().apply { result.samples.forEach { sample ->
            put(JSONObject().apply {
                put("threads", sample.threads); put("tokensPerSecond", sample.tokensPerSecond)
                put("loadMillis", sample.loadMillis); put("generatedTokens", sample.generatedTokens)
                put("generationMillis", sample.generationMillis)
                put("ttftMillis", sample.ttftMillis ?: JSONObject.NULL)
                put("processPssKb", sample.processPssKb ?: JSONObject.NULL)
            })
        } })
    }.toString(2)

    fun csv(result: CalibrationResult): String = buildString {
        append("threads,tokens_per_second,setup_ms,generated_tokens,generation_ms,ttft_ms,process_pss_kb\n")
        result.samples.forEach { s ->
            append(listOf(s.threads, s.tokensPerSecond, s.loadMillis, s.generatedTokens,
                s.generationMillis, s.ttftMillis ?: "", s.processPssKb ?: "").joinToString(","))
            append('\n')
        }
    }
}
