package app.logy.data

data class NoteSuggestion(val note: String, val durationMinutes: Int?)

fun matchingNoteSuggestions(entries: List<EventEntry>, query: String, limit: Int = 5): List<NoteSuggestion> {
    val value = query.trim()
    if (value.isEmpty()) return emptyList()
    return entries.asSequence()
        .filter { it.note.isNotBlank() && it.note.contains(value, ignoreCase = true) }
        .sortedWith(compareByDescending<EventEntry> { it.occurredAt }.thenByDescending { it.id })
        .map { NoteSuggestion(it.note.trim(), it.durationMinutes) }
        .distinctBy { it.note.lowercase() }
        .filterNot { it.note.equals(value, ignoreCase = true) }
        .take(limit)
        .toList()
}
