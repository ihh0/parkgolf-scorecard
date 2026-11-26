package com.parkgolf.score.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test

class FontZoomMathTest {
    private val max = 5   // FontScaleKey 6단계(ordinal 0..5)

    @Test fun noChange_whenSpanScaleOne() {
        assertEquals(0, targetOrdinalFor(0, 1f, max))
        assertEquals(3, targetOrdinalFor(3, 1f, max))
    }

    @Test fun zoomIn_increasesStep() {
        assertEquals(1, targetOrdinalFor(0, FONT_ZOOM_STEP_RATIO, max))
        assertEquals(2, targetOrdinalFor(0, FONT_ZOOM_STEP_RATIO * FONT_ZOOM_STEP_RATIO, max))
    }

    @Test fun zoomOut_decreasesStep() {
        assertEquals(2, targetOrdinalFor(3, 1f / FONT_ZOOM_STEP_RATIO, max))
    }

    @Test fun clampsToBounds() {
        assertEquals(max, targetOrdinalFor(0, 100f, max))
        assertEquals(0, targetOrdinalFor(5, 0.001f, max))
        assertEquals(0, targetOrdinalFor(0, 0.5f, max))
    }

    @Test fun stableFromAbsoluteStart() {
        val a = targetOrdinalFor(2, 1.4f, max)
        val b = targetOrdinalFor(2, 1.4f, max)
        assertEquals(a, b)
    }

    @Test fun nonPositiveSpan_returnsZeroClamped() {
        assertEquals(0, targetOrdinalFor(3, 0f, max))
        assertEquals(0, targetOrdinalFor(3, -1f, max))
    }
}
