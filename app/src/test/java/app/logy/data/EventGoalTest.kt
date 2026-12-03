package app.logy.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EventGoalTest {
    private val day = 86_400_000L
    private val event = EventSummary(1, "Exercise", "General", 0, day, null, null, 0, goalIntervalDays = 7)

    @Test
    fun durationRemainingIsAvailableAlongsideTimingWarnings() {
        val goal = event.copy(goalDurationMinutes = 90)
        val log = EventEntry(eventId = 1, occurredAt = 2 * day, durationMinutes = 60)
        val progress = eventGoalProgress(goal, listOf(log), 8 * day)

        assertEquals(EventGoalStatus.RED, progress?.status)
        assertEquals(30, progress?.remainingDurationMinutes)
        assertEquals(0, eventGoalProgress(goal, listOf(log.copy(durationMinutes = 120)), 8 * day)?.remainingDurationMinutes)
        assertNull(eventGoalProgress(event, listOf(log), 8 * day)?.remainingDurationMinutes)
    }

    @Test
    fun countdownUsesTheLatestLogAndUpdatesAtMinuteBoundaries() {
        val log = EventEntry(eventId = 1, occurredAt = 3 * day + 12_345)
        val due = log.occurredAt + 7 * day
        assertEquals(62L, eventGoalProgress(event, listOf(log), due - 61 * 60_000 - 1)?.remainingMinutes)
        assertEquals(61L, eventGoalProgress(event, listOf(log), due - 61 * 60_000)?.remainingMinutes)
        assertEquals(1L, eventGoalProgress(event, listOf(log), due - 1)?.remainingMinutes)
        assertEquals(0L, eventGoalProgress(event, listOf(log), due)?.remainingMinutes)
        assertEquals(-1L, eventGoalProgress(event, listOf(log), due + 1)?.remainingMillis)
    }

    @Test
    fun intervalOnlyWarnsAtTwoDaysAndEscalatesAtOneDay() {
        val log = EventEntry(eventId = 1, occurredAt = 3 * day)
        assertNull(eventGoalProgress(event, listOf(log), 8 * day - 1)?.status)
        assertEquals(EventGoalStatus.ORANGE, eventGoalProgress(event, listOf(log), 8 * day)?.status)
        assertEquals(EventGoalStatus.RED, eventGoalProgress(event, listOf(log), 9 * day)?.status)
        assertEquals(EventGoalStatus.RED, eventGoalProgress(event, listOf(log), 11 * day)?.status)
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
        assertEquals(EventGoalStatus.YELLOW, eventGoalProgress(goal, logs, 10 * day)?.status)
        assertNull(eventGoalProgress(goal.copy(goalDurationMinutes = 60), logs, 10 * day)?.status)
        assertNull(eventGoalProgress(event, logs, 10 * day)?.status)
        assertEquals(EventGoalStatus.ORANGE, eventGoalProgress(goal, logs.take(3), 14 * day)?.status)
    }

    @Test
    fun neverLoggedEventsUseCreationDateAndUnconfiguredEventsStayUnmarked() {
        assertEquals(EventGoalStatus.ORANGE, eventGoalProgress(event, emptyList(), 6 * day)?.status)
        assertNull(eventGoalProgress(event.copy(goalIntervalDays = null), emptyList(), 20 * day)?.status)
    }
}
