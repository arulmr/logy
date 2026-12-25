package app.logy.data

import androidx.room.withTransaction
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

internal class CloudStore(private val db: LogyDatabase) {
    private val dao = db.dao()
    private val metadata = db.cloudDao()

    suspend fun checkpoint() = metadata.checkpoint()

    suspend fun stageChanges(): List<CloudRecord> = db.withTransaction {
        val known = metadata.records().associateBy { it.id }
        val local = readLocalRecords()
        val pending = (known.keys + local.keys).mapNotNull { id ->
            val previous = known[id] ?: CloudRecord(id)
            if (previous.pendingVersion != null) previous
            else if (previous.body == local[id]) null
            else previous.copy(pendingVersion = UUID.randomUUID().toString(), pendingBody = local[id])
        }
        if (pending.isNotEmpty()) metadata.saveRecords(pending)
        pending.inPushOrder()
    }

    suspend fun pendingChanges() = metadata.records().filter { it.pendingVersion != null }.inPushOrder()

    suspend fun finishPush(records: List<CloudRecord>, accepted: Set<String>) {
        metadata.saveRecords(records.map { record ->
            if (record.id in accepted) {
                CloudRecord(record.id, record.pendingVersion, record.pendingBody)
            } else record.copy(pendingVersion = null, pendingBody = null)
        })
    }

    suspend fun applyRemote(uid: String, records: List<CloudRecord>, milliseconds: Long) = db.withTransaction {
        val checkpoint = metadata.checkpoint()
        check(checkpoint == null || checkpoint.uid == uid) { "This device is already linked to another Firebase account." }
        val known = metadata.records().associateBy { it.id }
        val incoming = records.filter { it.version != known[it.id]?.version }
        if (incoming.isNotEmpty()) {
            val events = dao.allEvents().associateBy { "event_${it.syncId}" }.toMutableMap()
            val entries = dao.allEntries().associateBy { "entry_${it.syncId}" }
            val categories = dao.allCategories().associateBy { categoryDocumentId(it.name) }

            for (record in incoming.filter { it.body != null }) {
                val body = JSONObject(requireNotNull(record.body))
                when {
                    record.id.startsWith("category_") -> {
                        val name = body.getString("name")
                        check(categoryDocumentId(name) == record.id)
                        dao.insertCategory(EventCategory(name, body.getLong("color")))
                    }
                    record.id.startsWith("event_") -> {
                        val old = events[record.id]
                        val event = TrackedEvent(
                            id = old?.id ?: 0,
                            name = body.getString("name"),
                            category = body.getString("category"),
                            color = body.getLong("color"),
                            createdAt = body.getLong("createdAt"),
                            archived = body.getBoolean("archived"),
                            goalIntervalDays = body.optionalInt("goalIntervalDays"),
                            goalDurationMinutes = body.optionalInt("goalDurationMinutes"),
                            syncId = record.id.removePrefix("event_")
                        )
                        events[record.id] = if (old == null) {
                            event.copy(id = dao.insertEvent(event))
                        } else {
                            dao.updateEvent(event)
                            event
                        }
                    }
                }
            }
            for (record in incoming.filter { it.id.startsWith("entry_") }) {
                val old = entries[record.id]
                if (record.body == null) {
                    old?.let { dao.deleteEntry(it) }
                    continue
                }
                val body = JSONObject(record.body)
                val parent = events[body.getString("event")] ?: continue
                val entry = EventEntry(
                    id = old?.id ?: 0,
                    eventId = parent.id,
                    occurredAt = body.getLong("occurredAt"),
                    note = body.getString("note"),
                    durationMinutes = body.optionalInt("durationMinutes"),
                    active = body.getBoolean("active"),
                    syncId = record.id.removePrefix("entry_")
                )
                if (old == null) dao.insertEntry(entry) else dao.updateEntry(entry)
            }
            for (record in incoming.filter { it.body == null }) {
                events[record.id]?.let { dao.deleteEvent(it) }
                categories[record.id]?.takeIf { it.name != "General" }?.let { dao.removeCategory(it.name) }
            }
            metadata.saveRecords(incoming)
        }
        if (checkpoint == null || milliseconds > checkpoint.milliseconds) {
            metadata.saveCheckpoint(CloudCheckpoint(uid, milliseconds))
        }
    }

    // Each JSON payload uses a fixed field order so the stored baseline can be compared to Room.
    private suspend fun readLocalRecords(): Map<String, String> = buildMap {
        val events = dao.allEvents().associateBy { it.id }
        for (category in dao.allCategories()) {
            put(categoryDocumentId(category.name), JSONObject().put("name", category.name).put("color", category.color).toString())
        }
        for (event in events.values) {
            put("event_${event.syncId}", JSONObject()
                .put("name", event.name)
                .put("category", event.category)
                .put("color", event.color)
                .put("createdAt", event.createdAt)
                .put("archived", event.archived)
                .put("goalIntervalDays", event.goalIntervalDays ?: JSONObject.NULL)
                .put("goalDurationMinutes", event.goalDurationMinutes ?: JSONObject.NULL)
                .toString())
        }
        for (entry in dao.allEntries()) {
            val event = events.getValue(entry.eventId)
            put("entry_${entry.syncId}", JSONObject()
                .put("event", "event_${event.syncId}")
                .put("occurredAt", entry.occurredAt)
                .put("note", entry.note)
                .put("durationMinutes", entry.durationMinutes ?: JSONObject.NULL)
                .put("active", entry.active)
                .toString())
        }
    }
}

private fun List<CloudRecord>.inPushOrder() = sortedBy {
    when {
        it.pendingBody != null && it.id.startsWith("category_") -> 0
        it.pendingBody != null && it.id.startsWith("event_") -> 1
        it.id.startsWith("entry_") -> 2
        it.id.startsWith("event_") -> 3
        else -> 4
    }
}

private fun JSONObject.optionalInt(name: String): Int? = if (isNull(name)) null else getInt(name)

private fun categoryDocumentId(name: String): String =
    "category_" + MessageDigest.getInstance("SHA-256").digest(name.toByteArray()).joinToString("") { "%02x".format(it) }
