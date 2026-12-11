package com.nyx.ai.autonomy

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VerificationTest {

    private fun specs(vararg items: EvidenceSpec) = items.toList()

    @Test
    fun `exit code evidence passes only on the expected code`() = runBlocking {
        val spec = EvidenceSpec(EvidenceKind.EXIT_CODE, expected = "0")
        assertTrue(TaskVerifier.verify(specs(spec), ObservationBundle(exitCode = 0)).passed)
        assertFalse(TaskVerifier.verify(specs(spec), ObservationBundle(exitCode = 1)).passed)
    }

    @Test
    fun `output contains is case insensitive`() = runBlocking {
        val spec = EvidenceSpec(EvidenceKind.OUTPUT_CONTAINS, expected = "BUILD SUCCESSFUL")
        val report = TaskVerifier.verify(specs(spec), ObservationBundle(stdout = "build successful in 12s"))
        assertTrue(report.passed)
    }

    @Test
    fun `missing expected output fails`() = runBlocking {
        val spec = EvidenceSpec(EvidenceKind.OUTPUT_CONTAINS, expected = "BUILD SUCCESSFUL")
        assertFalse(TaskVerifier.verify(specs(spec), ObservationBundle(stdout = "BUILD FAILED")).passed)
    }

    @Test
    fun `file evidence uses the injected probe`() = runBlocking {
        val spec = EvidenceSpec(EvidenceKind.FILE_EXISTS, target = "app/build/outputs/apk/app-debug.apk")
        val present = ObservationBundle(fileExists = { it.endsWith(".apk") })
        val absent = ObservationBundle(fileExists = { false })
        assertTrue(TaskVerifier.verify(specs(spec), present).passed)
        assertFalse(TaskVerifier.verify(specs(spec), absent).passed)
    }

    @Test
    fun `checksum evidence compares exact hex`() = runBlocking {
        val spec = EvidenceSpec(EvidenceKind.CHECKSUM_SHA256, target = "a.apk", expected = "ab".repeat(32))
        val good = ObservationBundle(checksum = { "AB".repeat(32) })
        val bad = ObservationBundle(checksum = { "de".repeat(32) })
        assertTrue(TaskVerifier.verify(specs(spec), good).passed)
        assertFalse(TaskVerifier.verify(specs(spec), bad).passed)
    }

    @Test
    fun `a failed tool call cannot be treated as completed work`() = runBlocking {
        val spec = EvidenceSpec(EvidenceKind.OUTPUT_CONTAINS, expected = "ok")
        val report = TaskVerifier.verify(specs(spec), ObservationBundle(stdout = "ok"), toolFailureCount = 1)
        assertFalse(report.passed)
        assertTrue(report.reason.orEmpty().isNotBlank())
    }

    @Test
    fun `no declared evidence requires non empty output and says so`() = runBlocking {
        val empty = TaskVerifier.verify(emptyList(), ObservationBundle(agentOutput = ""))
        val nonEmpty = TaskVerifier.verify(emptyList(), ObservationBundle(agentOutput = "done"))
        assertFalse(empty.passed)
        assertTrue(nonEmpty.passed)
        assertTrue(nonEmpty.results.single().detail.orEmpty().contains("only proves"))
    }

    @Test
    fun `evidence parser accepts the persisted object form`() {
        val raw = """{"specs":[{"kind":"exit_code","expected":"0"}],"results":[]}"""
        val parsed = EvidenceSpecParser.parse(raw)
        assertEquals(1, parsed.size)
        assertEquals(EvidenceKind.EXIT_CODE, parsed.single().kind)
    }

    @Test
    fun `evidence parser rejects incomplete specs`() {
        val raw = """[{"kind":"file_contains","target":"a"},{"kind":"exit_code","expected":"0"}]"""
        val parsed = EvidenceSpecParser.parse(raw)
        assertEquals(1, parsed.size)
        assertEquals(EvidenceKind.EXIT_CODE, parsed.single().kind)
    }

    @Test
    fun `durable verification fails closed instead of discarding malformed checks`() {
        val bad = listOf(
            "not JSON",
            """{"specs":null}""",
            """{"unexpected":[]}""",
            """{"specs":[{"kind":"unknown"}]}""",
            """[{"kind":"output_not_contains","expected":" "}]""",
            """[{"kind":"exit_code","expected":"no"},{"kind":"exit_code","expected":"0"}]""",
            """[{"kind":"checksum_sha256","target":"project.txt","expected":"abcd"}]""",
            List(9) { """{"kind":"exit_code","expected":"0"}""" }.joinToString(",", "[", "]"),
        )
        bad.forEach {
            try {
                EvidenceSpecParser.parseForExecution(it)
                org.junit.Assert.fail("Malformed check was accepted: $it")
            } catch (_: IllegalStateException) { }
        }
        assertTrue(EvidenceSpecParser.parseForExecution("""{"results":[]}""").isEmpty())
        assertTrue(EvidenceSpecParser.parseForExecution(null).isEmpty())
        assertEquals("0", EvidenceSpecParser.parseForExecution(
            """{"specs":[{"kind":"exit_code","expected":"0"}],"results":[]}"""
        ).single().expected)
    }

    @Test
    fun `recording failed verification preserves legacy declarations for resume`() = runBlocking {
        val old = """[{"kind":"exit_code","expected":"0"}]"""
        val checks = EvidenceSpecParser.parseForExecution(old)
        val report = TaskVerifier.verify(checks, ObservationBundle(exitCode = 1))
        assertFalse(report.passed)
        val persisted = EvidenceSpecParser.persistReport(checks, report)
        assertEquals(checks, EvidenceSpecParser.parseForExecution(persisted))
        assertFalse(TaskVerifier.verify(EvidenceSpecParser.parseForExecution(persisted),
            ObservationBundle(agentOutput = "claim of success")).passed)
    }

    @Test
    fun `invalid exit expectations never turn into a success expectation`() = runBlocking {
        listOf(null, "", "true", "99999999999").forEach { expected ->
            val report = TaskVerifier.verify(specs(EvidenceSpec(EvidenceKind.EXIT_CODE, expected = expected)),
                ObservationBundle(exitCode = 0))
            assertFalse(report.passed)
        }
    }

    @Test
    fun `absence requires an observed process rather than empty model output`() = runBlocking {
        val check = EvidenceSpec(EvidenceKind.OUTPUT_NOT_CONTAINS, expected = "error")
        assertFalse(TaskVerifier.verify(specs(check), ObservationBundle(agentOutput = "no errors")).passed)
        assertTrue(TaskVerifier.verify(specs(check), ObservationBundle(exitCode = 0, stdout = "done")).passed)
        assertFalse(TaskVerifier.verify(specs(check), ObservationBundle(exitCode = 0, stderr = "ERROR")).passed)
    }

    @Test
    fun `failure signature normalizes volatile values`() {
        val first = TaskVerifier.failureSignature("task-1", "Build failed at 0x9f3ac1 after 42 seconds")
        val second = TaskVerifier.failureSignature("task-1", "Build failed at 0x111111 after 7 seconds")
        assertNotNull(first)
        assertEquals(first, second)
    }

    @Test
    fun `retry is allowed within budget for read only work`() {
        val decision = RecoveryPolicy.decide(1, 3, idempotent = true, failureSignature = "sig", previousFailureSignatures = emptyList())
        assertEquals(RecoveryAction.RETRY, decision.action)
        assertTrue(decision.delayMillis > 0)
    }

    @Test
    fun `exhausted budget fails permanently for idempotent work`() {
        val decision = RecoveryPolicy.decide(3, 3, idempotent = true, failureSignature = "sig", previousFailureSignatures = emptyList())
        assertEquals(RecoveryAction.FAIL_PERMANENTLY, decision.action)
    }

    @Test
    fun `non idempotent work always requires review`() {
        val decision = RecoveryPolicy.decide(1, 3, idempotent = false, failureSignature = "sig", previousFailureSignatures = emptyList())
        assertEquals(RecoveryAction.NEEDS_REVIEW, decision.action)
    }

    @Test
    fun `repeated identical failure is not retried`() {
        val decision = RecoveryPolicy.decide(
            attemptCount = 1,
            maxAttempts = 5,
            idempotent = true,
            failureSignature = "same",
            previousFailureSignatures = listOf("same"),
        )
        assertEquals(RecoveryAction.FAIL_PERMANENTLY, decision.action)
    }
}
