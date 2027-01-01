package app.logy.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EventListOptionsTest {
    @Test
    fun searchScopeOnlyIncludesTheSelectedFields() {
        assertTrue(EventSearchScope.BOTH.matches("Morning Walk", "walk", false))
        assertTrue(EventSearchScope.BOTH.matches("Exercise", "walk", true))
        assertTrue(EventSearchScope.EVENT_NAMES.matches("Morning Walk", "walk", false))
        assertFalse(EventSearchScope.EVENT_NAMES.matches("Exercise", "walk", true))
        assertTrue(EventSearchScope.LOG_NOTES.matches("Exercise", "walk", true))
        assertFalse(EventSearchScope.LOG_NOTES.matches("Morning Walk", "walk", false))
        assertTrue(EventSearchScope.LOG_NOTES.matches("Exercise", "", false))
    }

    private val events = listOf(
        summary(1, "Zoo", "Personal", 300),
        summary(2, "alpha", "Work", 100),
        summary(3, "Beta", "Work", null),
        summary(4, "Delta", "Personal", 200)
    )

    @Test
    fun oldestLoggedIsDefaultOrderAndNeverLoggedComesFirst() {
        assertEquals(
            listOf(3L, 2L, 4L, 1L),
            applyEventListOptions(events, null, EventSort.OLDEST_LOGGED).map { it.id }
        )
    }

    @Test
    fun newestLoggedPlacesNeverLoggedLast() {
        assertEquals(
            listOf(1L, 4L, 2L, 3L),
            applyEventListOptions(events, null, EventSort.NEWEST_LOGGED).map { it.id }
        )
    }

    @Test
    fun filtersByCategoryAndSortsNamesIgnoringCase() {
        assertEquals(
            listOf(2L, 3L),
            applyEventListOptions(events, "Work", EventSort.NAME).map { it.id }
        )
    }

    @Test
    fun urgentGoalsComeFirstInDeadlineOrderAndOtherEventsKeepTheirOrder() {
        val sorted = events + listOf(summary(5, "Later", "Work", 400), summary(6, "Soon", "Work", 500))
        val goals = mapOf(
            1L to EventGoalProgress(100, EventGoalStatus.YELLOW, 30),
            2L to EventGoalProgress(100_000_000, EventGoalStatus.ORANGE, null),
            3L to EventGoalProgress(50, EventGoalStatus.RED, null),
            5L to EventGoalProgress(-1, EventGoalStatus.RED, null),
            6L to EventGoalProgress(50, EventGoalStatus.RED, null)
        )

        assertEquals(listOf(5L, 3L, 6L, 2L, 1L, 4L), prioritizeDueEvents(sorted, goals).map { it.id })
    }

    @Test
    fun dateRangeKeepsEventsThatHaveNoLogs() {
        val neverLogged = summary(5, "Never", "Personal", null)
        assertEquals(true, includeEventForDateRange(neverLogged, hasDateRange = true, hasLogsInRange = false))
        assertEquals(false, includeEventForDateRange(events.first().copy(entryCount = 1), hasDateRange = true, hasLogsInRange = false))
    }

    @Test
    fun searchSortingUsesNewestMatchingLogInsteadOfUnrelatedEventLog() {
        val adjusted = applySearchResultTimestamps(
            events,
            mapOf(
                1L to listOf(EventEntry(id = 10, eventId = 1, occurredAt = 50, note = "match")),
                2L to listOf(EventEntry(id = 11, eventId = 2, occurredAt = 250, note = "match"))
            )
        )

        assertEquals(listOf(2L, 1L, 3L, 4L), applyEventListOptions(adjusted, null, EventSort.NEWEST_LOGGED).map { it.id })
    }

    private fun summary(id: Long, name: String, category: String, lastEntry: Long?) = EventSummary(
        id = id,
        name = name,
        category = category,
        color = 0,
        createdAt = 0,
        lastEntry = lastEntry,
        lastNote = null,
        entryCount = 0
    )
}
