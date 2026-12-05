package com.uriel.storyflow.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SegmentPlannerTest {
    @Test
    fun remainderBecomesOneShortFinalClip() {
        assertEquals(
            listOf(ExportSegment(0, 30_000), ExportSegment(30_000, 60_000), ExportSegment(60_000, 65_123)),
            planSegments(65_123, 0, 65_123, 30),
        )
    }

    @Test
    fun exactMultipleDoesNotCreateAnEmptyFinalClip() {
        assertEquals(
            listOf(ExportSegment(0, 15_000), ExportSegment(15_000, 30_000)),
            planSegments(30_000, 0, 30_000, 15),
        )
    }

    @Test
    fun selectedRangeKeepsAbsoluteSourceOffsets() {
        assertEquals(
            listOf(ExportSegment(7_321, 22_321), ExportSegment(22_321, 26_001)),
            planSegments(90_000, 7_321, 26_001, 15),
        )
    }

    @Test
    fun clipLongerThanRangeReturnsTheWholeRange() {
        assertEquals(
            listOf(ExportSegment(100, 101)),
            planSegments(101, 100, 101, Int.MAX_VALUE),
        )
    }

    @Test
    fun invalidDurationRangeAndClipLengthAreRejected() {
        val invalidCalls = listOf<() -> Unit>(
            { planSegments(0, 0, 1, 15) },
            { planSegments(-1, 0, 1, 15) },
            { planSegments(100, -1, 50, 15) },
            { planSegments(100, 50, 50, 15) },
            { planSegments(100, 60, 50, 15) },
            { planSegments(100, 0, 101, 15) },
            { planSegments(100, 0, 100, 0) },
            { planSegments(100, 0, 100, -1) },
        )
        invalidCalls.forEach { call -> assertThrows(IllegalArgumentException::class.java) { call() } }
    }

    @Test
    fun timestampNearLongMaximumDoesNotOverflow() {
        val end = Long.MAX_VALUE
        assertEquals(
            listOf(ExportSegment(end - 1_500, end - 500), ExportSegment(end - 500, end)),
            planSegments(end, end - 1_500, end, 1),
        )
    }

    @Test
    fun excessiveCountIsRejectedBeforeAllocating() {
        assertThrows(IllegalArgumentException::class.java) {
            planSegments(Long.MAX_VALUE, 0, Long.MAX_VALUE, 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            planSegments(10_000_001, 0, 10_000_001, 1)
        }
    }

    @Test
    fun safetyBoundAllowsExactlyTenThousandClips() {
        val segments = planSegments(10_000_000, 0, 10_000_000, 1)
        assertEquals(10_000, segments.size)
        assertEquals(ExportSegment(0, 1_000), segments.first())
        assertEquals(ExportSegment(9_999_000, 10_000_000), segments.last())
    }
}
