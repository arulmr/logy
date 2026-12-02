package app.logy.data

enum class EventGoalStatus(val description: String) {
    RED("Log due within one day or overdue"),
    ORANGE("Log due within two days"),
    YELLOW("Minimum duration not reached")
}

private const val DAY_MILLIS = 86_400_000L

fun eventGoalStatus(event: EventSummary, entries: List<EventEntry>, now: Long): EventGoalStatus? {
    val interval = event.goalIntervalDays?.takeIf { it > 0 } ?: return null
    val window = interval * DAY_MILLIS
    val recorded = entries.filter { it.occurredAt <= now }
    val latest = recorded.maxOfOrNull { it.occurredAt } ?: event.createdAt.coerceAtMost(now)
    val remaining = window - (now - latest)
    if (remaining <= DAY_MILLIS) return EventGoalStatus.RED
    if (remaining <= 2 * DAY_MILLIS) return EventGoalStatus.ORANGE

    val target = event.goalDurationMinutes ?: return null
    val minutes = recorded.asSequence()
        .filter { it.occurredAt >= now - window }
        .sumOf { (it.durationMinutes ?: 0).toLong() }
    return EventGoalStatus.YELLOW.takeIf { minutes < target }
}
