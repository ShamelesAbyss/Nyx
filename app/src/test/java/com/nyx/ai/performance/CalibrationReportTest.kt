package com.nyx.ai.performance

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class CalibrationReportTest {
    private fun result() = CalibrationResult("/private/SECRET-PATH.gguf", 1234, "0.11.0", "SECRET-FINGERPRINT",
        1, 2, 10.0, listOf(CalibrationSample(2, 10.0, 1, 8, 800.0, 50.0, 12345)),
        0, 80, false, "a".repeat(64), 512, 1000)

    @Test fun exportOmitsPrivatePathsAndFingerprintAndRetainsMeasurementDefinitions() {
        val encoded = CalibrationReport.json(result())
        val json = JSONObject(encoded)
        assertFalse(encoded.contains("SECRET"))
        assertFalse(encoded.contains("modelPath"))
        assertEquals("a".repeat(64), json.getString("modelSha256"))
        assertEquals(1, json.getInt("sampleCount"))
        assertEquals(12345, json.getJSONArray("samples").getJSONObject(0).getLong("processPssKb"))
        assertTrue(json.getJSONObject("definitions").getString("processPssKb").contains("not peak"))
        val csv = CalibrationReport.csv(result())
        assertFalse(csv.contains("SECRET"))
        assertEquals(2, csv.trim().lines().size)
    }

    @Test fun repeatedTrialsSelectMedianRatherThanFastOutlier() {
        val samples = listOf(1.0, 2.0, 100.0).map { CalibrationSample(2, it, 1, 8) } +
            listOf(3.0, 4.0, 5.0).map { CalibrationSample(4, it, 1, 8) }
        val best = CalibrationPlanner.selectBest(samples)!!
        assertEquals(4, best.threads)
        assertEquals(4.0, best.tokensPerSecond, 0.0)
    }

    @Test fun evenMedianAndInvalidRatesAreHandled() {
        val samples = listOf(CalibrationSample(2, 2.0, 0, 1), CalibrationSample(2, 4.0, 0, 1),
            CalibrationSample(4, Double.NaN, 0, 1), CalibrationSample(4, Double.POSITIVE_INFINITY, 0, 1),
            CalibrationSample(0, 100.0, 0, 1))
        assertEquals(3.0, CalibrationPlanner.selectBest(samples)!!.tokensPerSecond, 0.0)
    }
}
