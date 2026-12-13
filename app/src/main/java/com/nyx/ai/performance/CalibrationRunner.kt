package com.nyx.ai.performance

import android.content.Context
import android.os.Debug
import com.nyx.ai.nativeinference.NativeGenerationOptions
import com.nyx.ai.nativeinference.NativePhase
import com.nyx.ai.nativeinference.NativeRuntime
import com.nyx.ai.network.ApiMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.security.MessageDigest

/** Opt-in real native calibration. All throughput includes prompt processing. */
class CalibrationRunner(private val context: Context) {
    suspend fun run(onProgress: (String) -> Unit = {}): CalibrationResult = withContext(Dispatchers.IO) {
        val status = NativeRuntime.status.value
        val path = status.modelPath
        require(status.loaded && path != null) { "Load a native GGUF model before calibrating." }
        require(status.phase == NativePhase.READY) { "Wait for active native generation to finish." }
        val original = NativeRuntime.currentOptions ?: error("Native options unavailable.")
        val capabilities = DeviceIntelligence.read(context)
        val gate = CalibrationPlanner.gate(capabilities, modelLoaded = true, objectiveRunning = false)
        require(gate.allowed) { gate.reason ?: "Calibration is unavailable." }
        val samples = mutableListOf<CalibrationSample>()
        val startedAt = System.nanoTime()
        var modelHash: String? = null
        try {
            withTimeout(CalibrationPlanner.TOTAL_BUDGET_MILLIS) {
                onProgress("Identifying model checksum…")
                val digest = MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(1024 * 1024)
                File(path).inputStream().use { input ->
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        digest.update(buffer, 0, count)
                    }
                }
                modelHash = digest.digest().joinToString("") { "%02x".format(it) }
                for (threads in CalibrationPlanner.candidateThreads(capabilities, original.cpuThreads)) {
                    val options = original.copy(cpuThreads = threads, temperature = 0.0)
                    // One warmup, followed by repeated comparable warm-prefix trials.
                    repeat(CalibrationPlanner.MEASURED_TRIALS + 1) { trial ->
                        currentCoroutineContext().ensureActive()
                        val observed = DeviceIntelligence.read(context)
                        require(CalibrationPlanner.gate(observed, true, false).allowed) { "Calibration stopped by thermal/battery safety gate." }
                        onProgress("$threads threads · ${if (trial == 0) "warmup" else "trial $trial/${CalibrationPlanner.MEASURED_TRIALS}"}")
                        val loadStarted = System.nanoTime()
                        NativeRuntime.load(path, options)
                        val setupMillis = (System.nanoTime() - loadStarted) / 1_000_000L
                        val generateStarted = System.nanoTime()
                        var ttftNanos: Long? = null
                        NativeRuntime.generate(path,
                            listOf(ApiMessage("user", "Reply with the single word READY.")), options,
                            NativeGenerationOptions(CalibrationPlanner.MAX_OUTPUT_TOKENS, 42)) {
                            if (ttftNanos == null) ttftNanos = System.nanoTime() - generateStarted
                        }
                        val elapsedNanos = System.nanoTime() - generateStarted
                        val tokens = NativeRuntime.status.value.generatedTokens ?: 0
                        require(tokens > 0 && elapsedNanos > 0) { "Calibration generated no usable tokens." }
                        if (trial > 0) samples += CalibrationSample(threads, tokens * 1_000_000_000.0 / elapsedNanos,
                            setupMillis, tokens, elapsedNanos / 1_000_000.0, ttftNanos?.div(1_000_000.0),
                            Debug.getPss().toLong())
                    }
                }
            }
        } catch (cancel: CancellationException) {
            throw cancel // Do not save incomplete samples or continue after Stop/deadline.
        } finally {
            // The native cancellation fence joins active work before restoration.
            withContext(NonCancellable) { NativeRuntime.load(path, original) }
        }
        val best = CalibrationPlanner.selectBest(samples) ?: error("No usable calibration samples.")
        val finalState = DeviceIntelligence.read(context)
        CalibrationResult(path, File(path).length(), PerformanceController.runtimeVersion(), capabilities.fingerprint,
            System.currentTimeMillis(), best.threads, best.tokensPerSecond, samples,
            finalState.thermalStatus, finalState.batteryPercent, finalState.charging,
            requireNotNull(modelHash), original.contextLength, (System.nanoTime() - startedAt) / 1_000_000L)
    }
}
