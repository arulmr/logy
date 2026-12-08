package app.logy.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun formatDateTime(time: Long): String =
    SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(time))

fun formatDate(time: Long): String =
    SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(time))

fun formatElapsed(time: Long?, now: Long = System.currentTimeMillis()): String {
    if (time == null) return "No entries yet"
    val totalMinutes = abs(now - time) / 60_000
    if (totalMinutes == 0L) return if (time > now) "in <1m" else "just now"
    val days = totalMinutes / 1_440
    val hours = totalMinutes / 60 % 24
    val minutes = totalMinutes % 60
    val duration = buildList {
        if (days > 0) add("${days}d")
        if (hours > 0) add("${hours}h")
        if (minutes > 0) add("${minutes}m")
    }.joinToString(" ")
    return if (time > now) "in $duration" else "$duration ago"
}

internal fun parseDurationMinutes(hours: String, minutes: String): Int? {
    val hoursValue = hours.ifEmpty { "0" }.toIntOrNull() ?: return null
    val minutesValue = minutes.ifEmpty { "0" }.toIntOrNull() ?: return null
    if (hoursValue < 0 || minutesValue < 0) return null
    val total = hoursValue * 60L + minutesValue
    return total.takeIf { it <= Int.MAX_VALUE }?.toInt()
}

fun formatDuration(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
        hours > 0 -> "${hours}h"
        else -> "${minutes}m"
    }
}
