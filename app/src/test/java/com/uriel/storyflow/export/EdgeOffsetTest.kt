package com.uriel.storyflow.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EdgeOffsetTest {
    @Test fun startOffsetSkipsTheLeadingSeconds() {
        assertEquals(listOf(ExportSegment(10000, 25000), ExportSegment(25000, 40000), ExportSegment(40000, 55000), ExportSegment(55000, 65000)), planSegmentsFromEdge(65000, 0, 65000, 15, SplitAnchor.START, 10000))
    }
    @Test fun endOffsetSkipsTailAndKeepsRemainderFirst() {
        assertEquals(listOf(ExportSegment(0, 10000), ExportSegment(10000, 25000), ExportSegment(25000, 40000), ExportSegment(40000, 55000)), planSegmentsFromEdge(65000, 0, 65000, 15, SplitAnchor.END, 10000))
    }
    @Test fun endAlignedExactMultipleHasNoEmptyPart() {
        assertEquals(listOf(ExportSegment(0, 15000), ExportSegment(15000, 30000)), planSegmentsFromEdge(40000, 0, 40000, 15, SplitAnchor.END, 10000))
    }
    @Test fun offsetsRespectTrimRangeAndMilliseconds() {
        assertEquals(listOf(ExportSegment(10321, 25321), ExportSegment(25321, 30000)), planSegmentsFromEdge(50000, 10000, 30000, 15, SplitAnchor.START, 321))
        assertEquals(listOf(ExportSegment(10000, 14679), ExportSegment(14679, 29679)), planSegmentsFromEdge(50000, 10000, 30000, 15, SplitAnchor.END, 321))
    }
    @Test fun invalidOffsetsAreRejectedBeforePlanning() {
        for (anchor in SplitAnchor.entries) {
            assertThrows(IllegalArgumentException::class.java) { planSegmentsFromEdge(5000, 0, 5000, 15, anchor, -1) }
            assertThrows(IllegalArgumentException::class.java) { planSegmentsFromEdge(5000, 0, 5000, 15, anchor, 5000) }
        }
    }
}
