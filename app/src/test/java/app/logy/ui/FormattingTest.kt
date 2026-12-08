package app.logy.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormattingTest {
    @Test
    fun durationAcceptsMinutesAbove59AndNormalizesThem() {
        assertEquals(145, parseDurationMinutes("1", "85"))
        assertEquals("2h 25m", parseDurationMinutes("1", "85")?.let(::formatDuration))
        assertEquals(85, parseDurationMinutes("", "85"))
        assertEquals(0, parseDurationMinutes("", ""))
        assertNull(parseDurationMinutes("35791394", "8"))
        assertNull(parseDurationMinutes("0", "-1"))
    }

    @Test
    fun elapsedLabelsIncludeDaysHoursAndMinutes() {
        val now = 3_000_000_000L
        val sample = (24 * 60 + 3 * 60 + 42) * 60_000L
        assertEquals("1d 3h 42m ago", formatElapsed(now - sample, now))
        assertEquals("in 1d 3h 42m", formatElapsed(now + sample, now))
        assertEquals("35d 2m ago", formatElapsed(now - (35 * 1_440 + 2) * 60_000L, now))
    }

    @Test
    fun elapsedLabelsDistinguishPastAndFuture() {
        val now = 10_000_000L
        assertEquals("in 1h", formatElapsed(now + 3_600_000, now))
        assertEquals("1h ago", formatElapsed(now - 3_600_000, now))
        assertEquals("in <1m", formatElapsed(now + 1, now))
        assertEquals("just now", formatElapsed(now, now))
        assertEquals("No entries yet", formatElapsed(null, now))
    }
}
