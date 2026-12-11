package com.nyx.ai.workbench

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WorkbenchProvenanceTest {
    @get:Rule val temporary = TemporaryFolder()
    private fun approval() = WorkbenchAuthorization(true, true, listOf("https://example.com/"), mapOf("report.md" to ArtifactFormat.MARKDOWN)).validate()
    @Test fun completedFilesCannotHideMissingResearch() {
        val store = WorkbenchStore(temporary.newFolder(), "objective")
        val file = store.writeArtifact("report.md", ArtifactFormat.MARKDOWN, "A model claimed it researched this.".toByteArray())
        val witnesses = listOf(WorkbenchCompletionPolicy.WriteWitness("task", file.fileName, file.sha256))
        assertEquals(listOf("source:https://example.com/", "citation:https://example.com/"), WorkbenchCompletionPolicy.missing(approval(), store, mapOf("task" to 1), witnesses))
        store.recordSource(ResearchSource("https://example.com/", status = "FAILED", note = "Offline"))
        assertFalse(WorkbenchCompletionPolicy.missingSources(approval(), store).isEmpty())
    }
    @Test fun resumedTaskCannotReuseInterruptedWriteReceipt() {
        val root = temporary.newFolder()
        val approval = WorkbenchAuthorization(enabled = true,
            requiredFiles = mapOf("report.md" to ArtifactFormat.MARKDOWN)).validate()
        val bytes = "# Verified local report\nSame bytes across retry.\n".toByteArray()
        val original = WorkbenchStore(root, "objective").writeArtifact("report.md", ArtifactFormat.MARKDOWN, bytes)
        val interrupted = WorkbenchCompletionPolicy.WriteWitness("task", original.fileName, original.sha256,
            tool = WorkbenchAgentTools.WRITE, attempt = 1)
        val reopened = WorkbenchStore(root, "objective")
        fun roundTrip(receipt: WorkbenchCompletionPolicy.WriteWitness) =
            WorkbenchCompletionPolicy.WriteWitness.fromJson(receipt.taskId, JSONObject(receipt.toJson().toString()))

        // The bytes survived an interruption, but the new attempt has not observed a write.
        assertArrayEquals(bytes, reopened.readArtifact(original))
        assertEquals(listOf("report.md"), WorkbenchCompletionPolicy.missing(
            approval, reopened, mapOf("task" to 2), listOf(roundTrip(interrupted))))
        assertEquals(listOf("report.md"), WorkbenchCompletionPolicy.missing(
            approval, reopened, mapOf("task" to 2), listOf(roundTrip(interrupted.copy(attempt = null)))))
        assertTrue(WorkbenchCompletionPolicy.missing(
            approval, reopened, mapOf("task" to 1), listOf(roundTrip(interrupted.copy(attempt = null)))).isEmpty())

        // A real, idempotent write from the completed attempt can re-establish the evidence.
        val observed = reopened.writeArtifact("report.md", ArtifactFormat.MARKDOWN, bytes)
        assertEquals(original, observed)
        val fresh = roundTrip(interrupted.copy(sha256 = observed.sha256, attempt = 2))
        assertTrue(WorkbenchCompletionPolicy.missing(
            approval, reopened, mapOf("task" to 2), listOf(interrupted, fresh)).isEmpty())

        // Keep refusing completion if the verified file changed, even with a current receipt.
        java.io.File(root, "objective/artifacts/report.md").writeText("# Changed bytes")
        assertEquals(listOf("report.md"), WorkbenchCompletionPolicy.missing(
            approval, reopened, mapOf("task" to 2), listOf(fresh)))
    }

    @Test fun malformedAttemptCannotFallBackToLegacyReceipt() {
        val legacy = JSONObject().put("name", "report.md").put("sha256", "0".repeat(64))
        assertTrue(WorkbenchCompletionPolicy.WriteWitness.fromJson("task", legacy)
            .matchesCompletedAttempt(mapOf("task" to 1)))
        for (invalid in listOf(0, -1, "1", 1.25, JSONObject.NULL)) {
            val malformed = JSONObject(legacy.toString()).put("attempt", invalid)
            assertThrows(IllegalArgumentException::class.java) {
                WorkbenchCompletionPolicy.WriteWitness.fromJson("task", malformed)
            }
        }
    }

    @Test fun realRetainedSourceRequiredAndReopened() {
        val root = temporary.newFolder()
        val store = WorkbenchStore(root, "objective")
        store.recordSource(ResearchSource("https://example.com/", title = "Example", status = "FETCHED"), "actual source bytes".toByteArray())
        assertTrue(WorkbenchCompletionPolicy.missingSources(approval(), store).isEmpty())
        assertTrue(WorkbenchCompletionPolicy.missingSources(approval(), WorkbenchStore(root, "objective")).isEmpty())
    }
}
