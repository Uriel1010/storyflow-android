package com.uriel.storyflow.export

data class ExportSegment(val startMs: Long, val endMs: Long)
enum class SplitAnchor { START, END }

/** Offset skips material at the chosen edge; output remains chronological. */
fun planSegmentsFromEdge(durationMs: Long, startMs: Long, endMs: Long, segmentSeconds: Int, anchor: SplitAnchor, offsetMs: Long): List<ExportSegment> {
    require(startMs >= 0 && startMs < endMs && endMs <= durationMs) { "Choose a valid video range." }
    require(offsetMs >= 0 && offsetMs < endMs - startMs) { "Offset must be shorter than the selected video range." }
    return if (anchor == SplitAnchor.START) planSegments(durationMs, startMs + offsetMs, endMs, segmentSeconds, anchor)
    else planSegments(durationMs, startMs, endMs - offsetMs, segmentSeconds, anchor)
}

/**
 * Plans contiguous, non-empty segments inside the selected source range.
 * The 10,000-segment safety bound protects memory and accidental huge export jobs.
 */
fun planSegments(
    durationMs: Long,
    startMs: Long,
    endMs: Long,
    segmentSeconds: Int,
    anchor: SplitAnchor = SplitAnchor.START,
): List<ExportSegment> {
    require(durationMs > 0) { "Video duration must be positive." }
    require(startMs >= 0 && startMs < endMs && endMs <= durationMs) {
        "Choose a non-empty range inside the video."
    }
    require(segmentSeconds > 0) { "Segment duration must be at least one second." }
    val length = segmentSeconds.toLong() * 1_000L
    val selectedDuration = endMs - startMs
    val count = 1L + (selectedDuration - 1L) / length
    require(count <= 10_000L) { "This range creates more than 10,000 clips. Increase the clip duration." }
    return buildList(count.toInt()) {
        var cursor = startMs
        val remainder = selectedDuration % length
        if (anchor == SplitAnchor.END && remainder > 0) {
            add(ExportSegment(cursor, cursor + remainder))
            cursor += remainder
        }
        while (cursor < endMs) {
            // Subtraction first avoids overflow for extreme Long-valued timestamps.
            val next = cursor + minOf(length, endMs - cursor)
            add(ExportSegment(cursor, next))
            cursor = next
        }
    }
}
