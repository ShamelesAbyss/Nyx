package com.nyx.ai.nativeinference

import com.nyx.ai.network.ApiMessage
import com.nyx.ai.network.InferenceOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/** Opt-in real GGUF JNI check; Linux host only, never a default mocked/model compatibility pass. */
object NativeBedrockHostJniSmoke {
    @JvmStatic fun main(args: Array<String>) {
        require(args.size == 1) { "Pass an authorized external instruct GGUF" }
        val file = File(args[0]).canonicalFile
        val metadata = GgufMetadataParser.read(file)
        require(metadata.trainingContext >= 513)
        println("REAL_BEDROCK_MODEL architecture=${metadata.architecture} name=${metadata.name}")
        NativeBindings.ensureLibrary()
        fun load() {
            NativeBindings.beginOperation()
            require(NativeBindings.load(file.path.toByteArray(), 513, 4) == 768) { "513-position request must allocate 768 positions" }
        }
        fun generate(user: String): Pair<Int, String> {
            NativeBindings.beginOperation()
            val sink = NativeTokenSink { }
            val count = NativeBindings.generate(arrayOf("user".toByteArray()), arrayOf(user.toByteArray()), 0f, 32, 42, sink)
            return count to sink.finish()
        }
        try {
            load()
            println("REAL_BEDROCK_JNI_ALLOCATION_OK requested=513 allocated=768")
            val prompt = "What is the capital of France?"
            val first = generate(prompt)
            require(first.first in 1..32 && first.second.isNotBlank())
            require(generate(prompt) == first) { "Exact token prefix replay changed greedy result" }
            println("REAL_BEDROCK_JNI_EXACT_PREFIX_OK tokens=${first.first}")
            val changed = "What is the capital of Germany?"
            val reused = generate(changed)
            NativeBindings.unload()
            load()
            require(generate(changed) == reused) { "Changed prefix reuse differs from a clean session" }
            println("REAL_BEDROCK_JNI_CHANGED_PREFIX_OK")
        } finally { NativeBindings.unload(); NativeBindings.unload() }
        println("REAL_BEDROCK_JNI_SAFE_UNLOAD_OK (Linux host, not Android)")
        assertQueuedStopWithRealBackend(file)
    }

    private fun assertQueuedStopWithRealBackend(file: File) = runBlocking {
        val runtime = NativeSessionRuntime({ metadata, bytes, context ->
            nativeAdmission(metadata, bytes, context, 8L * 1024 * 1024 * 1024, 0, false, 512)
        })
        val options = InferenceOptions(temperature = 0.0, contextLength = 513, cpuThreads = 4)
        val generation = NativeGenerationOptions(maxOutputTokens = 32, seed = 42)
        val messages = listOf(ApiMessage("user", "What is the capital of France?"))
        val firstToken = CompletableDeferred<Unit>()
        val releaseWorker = CountDownLatch(1)
        val queuedEmitted = AtomicBoolean()
        suspend fun requireCancelled(await: suspend () -> Unit) {
            try {
                await()
            } catch (_: CancellationException) {
                return
            }
            error("Request submitted before Stop was not cancelled")
        }
        try {
            val baseline = runtime.generate(file.path, messages, options, generation) { }
            require(baseline.isNotBlank())
            val active = async(Dispatchers.IO, start = CoroutineStart.UNDISPATCHED) {
                runtime.generate(file.path, messages, options, generation) {
                    if (firstToken.complete(Unit)) {
                        check(releaseWorker.await(30, TimeUnit.SECONDS)) { "Host real-token gate timed out" }
                    }
                }
            }
            try {
                withTimeout(30_000) { firstToken.await() }
                val queued = async(Dispatchers.IO, start = CoroutineStart.UNDISPATCHED) {
                    runtime.generate(file.path, messages, options, generation) { queuedEmitted.set(true) }
                }
                check(!queued.isCompleted)
                runtime.cancel()
                releaseWorker.countDown()
                requireCancelled { active.await() }
                requireCancelled { queued.await() }
                check(!queuedEmitted.get()) { "Cancelled queue unexpectedly emitted output" }
                check(runtime.generate(file.path, messages, options, generation) { } == baseline) {
                    "Fresh request failed to recover the original greedy result"
                }
                println("REAL_BEDROCK_JNI_QUEUED_STOP_OK (Linux host, not Android)")
            } finally {
                releaseWorker.countDown()
            }
        } finally {
            runtime.unload()
        }
    }
}
