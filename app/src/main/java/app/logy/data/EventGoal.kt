package app.logy.data

enum class EventGoalStatus(val description: String) {
    RED("Log due within one day or overdue"),
    ORANGE("Log due within two days"),
    YELLOW("Minimum duration not reached")
}

private const val DAY_MILLIS = 86_400_000L

data class EventGoalProgress(
    val remainingMillis: Long,
    val status: EventGoalStatus?,
    val remainingDurationMinutes: Int?
) {
    val remainingMinutes: Long
        get() = if (remainingMillis > 0) (remainingMillis - 1) / 60_000 + 1 else 0
}

fun eventGoalProgress(event: EventSummary, entries: List<EventEntry>, now: Long): EventGoalProgress? {
    val interval = event.goalIntervalDays?.takeIf { it > 0 } ?: return null
    val window = interval * DAY_MILLIS
    val recorded = entries.filter { it.occurredAt <= now }
    val latest = recorded.maxOfOrNull { it.occurredAt } ?: event.createdAt.coerceAtMost(now)
    val remaining = window - (now - latest)
    val durationRemaining = event.goalDurationMinutes?.let { target ->
        val minutes = recorded.asSequence()
            .filter { it.occurredAt >= now - window }
            .sumOf { (it.durationMinutes ?: 0).coerceAtLeast(0).toLong() }
        (target - minutes).coerceAtLeast(0).toInt()
    }
    val status = when {
        remaining <= DAY_MILLIS -> EventGoalStatus.RED
        remaining <= 2 * DAY_MILLIS -> EventGoalStatus.ORANGE
        durationRemaining != null && durationRemaining > 0 -> EventGoalStatus.YELLOW
        else -> null
    }
    return EventGoalProgress(remaining, status, durationRemaining)
}
