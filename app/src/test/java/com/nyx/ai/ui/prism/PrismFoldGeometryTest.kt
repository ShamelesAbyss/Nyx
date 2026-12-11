package com.nyx.ai.ui.prism

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrismFoldGeometryTest {
    @Test fun asymmetricVerticalFoldUsesTheLargerUnobstructedPane() {
        assertEquals(PrismContinuousPane(390, 610),
            prismContinuousPane(1000, 20f, PrismFold(true, 390, 410)))
        assertEquals(PrismContinuousPane(0, 700),
            prismContinuousPane(1000, 0f, PrismFold(true, 700, 730)))
    }

    @Test fun zeroWidthSeparatingFoldStillSplitsTheViewport() {
        assertEquals(PrismContinuousPane(0, 500),
            prismContinuousPane(1000, 0f, PrismFold(true, 500, 500)))
    }

    @Test fun fractionalOriginRoundsAwayFromPhysicalHinge() {
        assertEquals(PrismContinuousPane(460, 540),
            prismContinuousPane(1000, 20.4f, PrismFold(false, 460, 480)))
    }

    @Test fun handlesViewportPartiallyIntersectingFold() {
        assertEquals(PrismContinuousPane(20, 380),
            prismContinuousPane(400, 100f, PrismFold(false, 90, 120)))
        assertEquals(PrismContinuousPane(0, 390),
            prismContinuousPane(400, 100f, PrismFold(false, 490, 520)))
    }

    @Test fun ignoresOffscreenOrInvalidFeature() {
        assertNull(prismContinuousPane(600, 100f, PrismFold(true, 10, 30)))
        assertNull(prismContinuousPane(600, 100f, PrismFold(true, 710, 720)))
        assertNull(prismContinuousPane(600, Float.NaN, PrismFold(true, 200, 210)))
        assertNull(prismContinuousPane(600, 0f, PrismFold(false, 99, 98)))
        assertNull(prismContinuousPane(0, 0f, PrismFold(false, 10, 30)))
    }
}
