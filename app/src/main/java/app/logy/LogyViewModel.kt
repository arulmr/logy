package app.logy

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.logy.data.CsvBackup
import app.logy.data.EventCategory
import app.logy.data.EventEntry
import app.logy.data.EventSearchScope
import app.logy.data.EventSummary
import app.logy.data.TrackedEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.Reader

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class LogyViewModel(application: Application) : AndroidViewModel(application) {
    private val database = (application as LogyApplication).database
    private val dao = database.dao()
    val cloudSync = CloudSync(application, database, viewModelScope)
    private val prefs = application.getSharedPreferences("appearance", 0)

    val events: StateFlow<List<EventSummary>> = dao.observeEvents().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allEntries: StateFlow<List<EventEntry>> = dao.observeAllEntries().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val categories: StateFlow<List<EventCategory>> = dao.observeCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _theme = MutableStateFlow(runCatching { ThemeMode.valueOf(prefs.getString("theme", ThemeMode.SYSTEM.name)!!) }.getOrDefault(ThemeMode.SYSTEM))
    val theme: StateFlow<ThemeMode> = _theme
    private val searchPrefs = application.getSharedPreferences("search", 0)
    private val _searchScope = MutableStateFlow(
        EventSearchScope.entries.firstOrNull { it.name == searchPrefs.getString("scope", null) }
            ?: EventSearchScope.BOTH
    )
    val searchScope: StateFlow<EventSearchScope> = _searchScope

    fun event(id: Long): Flow<TrackedEvent?> = dao.observeEvent(id)
    fun entries(id: Long): Flow<List<EventEntry>> = dao.observeEntries(id)

    fun setTheme(mode: ThemeMode) { _theme.value = mode; prefs.edit().putString("theme", mode.name).apply() }
    fun setSearchScope(scope: EventSearchScope) {
        _searchScope.value = scope
        searchPrefs.edit().putString("scope", scope.name).apply()
    }
    fun saveEvent(event: TrackedEvent) = viewModelScope.launch {
        val trimmed = event.copy(name = event.name.trim())
        if (trimmed.id == 0L) dao.insertEvent(trimmed) else dao.updateEvent(trimmed)
    }
    fun addEntry(eventId: Long, occurredAt: Long, note: String, durationMinutes: Int?, active: Boolean) = viewModelScope.launch { dao.insertEntry(EventEntry(eventId = eventId, occurredAt = occurredAt, note = note.trim(), durationMinutes = durationMinutes, active = active)) }
    fun updateEntry(entry: EventEntry, occurredAt: Long, note: String, durationMinutes: Int?, active: Boolean) = viewModelScope.launch { dao.updateEntry(entry.copy(occurredAt = occurredAt, note = note.trim(), durationMinutes = durationMinutes, active = active)) }
    fun addCategory(name: String, color: Long) = viewModelScope.launch { dao.insertCategory(EventCategory(name.trim(), color)) }
    fun updateCategory(oldName: String, name: String, color: Long) = viewModelScope.launch { dao.renameCategory(oldName, EventCategory(name.trim(), color)) }
    fun deleteCategory(category: EventCategory) = viewModelScope.launch { if (category.name != "General") dao.removeCategory(category.name) }
    fun deleteEvent(event: TrackedEvent) = viewModelScope.launch { dao.deleteEvent(event) }
    fun setEventArchived(id: Long, archived: Boolean) = viewModelScope.launch { dao.setEventArchived(id, archived) }
    fun deleteEntry(entry: EventEntry) = viewModelScope.launch { dao.deleteEntry(entry) }
    fun transferEntry(entry: EventEntry, destinationId: Long, move: Boolean, onResult: (Boolean) -> Unit) =
        viewModelScope.launch {
            val transferred = if (move) dao.moveEntry(entry.id, entry.eventId, destinationId) == 1
            else dao.copyEntry(entry.id, entry.eventId, destinationId) != -1L
            onResult(transferred)
        }

    suspend fun exportCsv(): String = CsvBackup.export(dao.allCategories(), dao.allEvents(), dao.allEntries())
    suspend fun importCsv(reader: Reader) { val backup = CsvBackup.import(reader); dao.replaceAll(backup.categories, backup.events, backup.entries) }
}
