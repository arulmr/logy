package app.logy.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattingTest {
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
