package app.logy.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EventGoalTest {
    private val day = 86_400_000L
    private val event = EventSummary(1, "Exercise", "General", 0, day, null, null, 0, goalIntervalDays = 7)

    @Test
    fun intervalOnlyWarnsAtTwoDaysAndEscalatesAtOneDay() {
        val log = EventEntry(eventId = 1, occurredAt = 3 * day)
        assertNull(eventGoalStatus(event, listOf(log), 8 * day - 1))
        assertEquals(EventGoalStatus.ORANGE, eventGoalStatus(event, listOf(log), 8 * day))
        assertEquals(EventGoalStatus.RED, eventGoalStatus(event, listOf(log), 9 * day))
        assertEquals(EventGoalStatus.RED, eventGoalStatus(event, listOf(log), 11 * day))
    }

    @Test
    fun durationCountsOnlyLogsInTheRollingWindow() {
        val goal = event.copy(goalDurationMinutes = 90)
        val logs = listOf(
            EventEntry(eventId = 1, occurredAt = day, durationMinutes = 90),
            EventEntry(eventId = 1, occurredAt = 8 * day, durationMinutes = 40),
            EventEntry(eventId = 1, occurredAt = 9 * day, durationMinutes = 20),
            EventEntry(eventId = 1, occurredAt = 11 * day, durationMinutes = 90)
        )
        assertEquals(EventGoalStatus.YELLOW, eventGoalStatus(goal, logs, 10 * day))
        assertNull(eventGoalStatus(goal.copy(goalDurationMinutes = 60), logs, 10 * day))
        assertNull(eventGoalStatus(event, logs, 10 * day))
        assertEquals(EventGoalStatus.ORANGE, eventGoalStatus(goal, logs.take(3), 14 * day))
    }

    @Test
    fun neverLoggedEventsUseCreationDateAndUnconfiguredEventsStayUnmarked() {
        assertEquals(EventGoalStatus.ORANGE, eventGoalStatus(event, emptyList(), 6 * day))
        assertNull(eventGoalStatus(event.copy(goalIntervalDays = null), emptyList(), 20 * day))
    }
}
