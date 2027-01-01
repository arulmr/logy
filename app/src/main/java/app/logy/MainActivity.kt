package app.logy

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.logy.data.EventCategory
import app.logy.data.EventEntry
import app.logy.data.EventGoalStatus
import app.logy.data.EventGoalProgress
import app.logy.data.eventGoalProgress
import app.logy.data.EventSummary
import app.logy.data.EventSort
import app.logy.data.EventSearchScope
import app.logy.data.TrackedEvent
import app.logy.data.applyEventListOptions
import app.logy.data.applySearchResultTimestamps
import app.logy.data.includeEventForDateRange
import app.logy.data.matchingNoteSuggestions
import app.logy.data.prioritizeDueEvents
import app.logy.ui.LogyTheme
import app.logy.ui.formatDate
import app.logy.ui.formatDateTime
import app.logy.ui.formatDuration
import app.logy.ui.formatElapsed
import app.logy.ui.parseDurationMinutes
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

class MainActivity : FragmentActivity() {
    private val viewModel: LogyViewModel by viewModels()
    private lateinit var pinSecurity: PinSecurity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pinSecurity = PinSecurity(this)
        enableEdgeToEdge()
        setContent {
            val theme by viewModel.theme.collectAsStateWithLifecycle()
            var securityVersion by remember { mutableIntStateOf(0) }
            val hasPin = remember(securityVersion) { pinSecurity.hasPin() }
            val biometricEnabled = remember(securityVersion) { pinSecurity.isBiometricEnabled() }
            val biometricAvailable = remember {
                BiometricManager.from(this).canAuthenticate(BIOMETRIC_AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS
            }
            var unlocked by remember { mutableStateOf(!hasPin) }
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, hasPin) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP && hasPin) unlocked = false
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LogyTheme(theme) {
                if (hasPin && !unlocked) {
                    PinLockScreen(
                        verifyPin = pinSecurity::verify,
                        biometricAvailable = biometricAvailable && biometricEnabled,
                        useBiometric = { authenticateWithBiometric { unlocked = true } },
                        unlock = { unlocked = true }
                    )
                } else {
                    LogyApp(
                        viewModel = viewModel,
                        hasPin = hasPin,
                        biometricAvailable = biometricAvailable,
                        biometricEnabled = biometricEnabled,
                        verifyPin = pinSecurity::verify,
                        setPin = { pin -> pinSecurity.setPin(pin); securityVersion++ },
                        removePin = { pinSecurity.removePin(); securityVersion++ },
                        setBiometric = { enabled -> pinSecurity.setBiometricEnabled(enabled); securityVersion++ }
                    )
                }
            }
        }
    }

    private fun authenticateWithBiometric(onSuccess: () -> Unit) {
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Logy")
            .setSubtitle("Use your device biometric")
            .setAllowedAuthenticators(BIOMETRIC_AUTHENTICATORS)
            .setNegativeButtonText("Use PIN")
            .build()
        prompt.authenticate(info)
    }

    private companion object {
        const val BIOMETRIC_AUTHENTICATORS = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
    }
}

@Composable
private fun PinLockScreen(
    verifyPin: (String) -> Boolean,
    biometricAvailable: Boolean,
    useBiometric: () -> Unit,
    unlock: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    BackHandler { }
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(Icons.Outlined.Lock, null, Modifier.padding(18.dp).size(34.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(20.dp))
            Text("Unlock Logy", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Enter your four-digit PIN", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(22.dp))
            PinDots(pin.length)
            error?.let { Text(it, Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(18.dp))
            PinKeypad(
                addDigit = { digit ->
                    if (pin.length < 4) {
                        val next = pin + digit
                        pin = next
                        error = null
                        if (next.length == 4) {
                            if (verifyPin(next)) unlock() else { pin = ""; error = "Incorrect PIN" }
                        }
                    }
                },
                backspace = { pin = pin.dropLast(1); error = null }
            )
            if (biometricAvailable) {
                TextButton(onClick = useBiometric, modifier = Modifier.padding(top = 10.dp)) {
                    Icon(Icons.Outlined.Fingerprint, null)
                    Text("Use biometric", Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun PinDots(length: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(4) { index ->
            Surface(
                modifier = Modifier.size(16.dp),
                shape = CircleShape,
                color = if (index < length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
            ) { }
        }
    }
}

@Composable
private fun PinKeypad(addDigit: (String) -> Unit, backspace: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { digit -> PinKey(digit) { addDigit(digit) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(68.dp))
            PinKey("0") { addDigit("0") }
            Surface(
                modifier = Modifier.size(68.dp).clip(CircleShape).clickable(onClick = backspace),
                shape = CircleShape,
                color = Color.Transparent
            ) { Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Outlined.Backspace, "Delete digit") } }
        }
    }
}

@Composable
private fun PinKey(digit: String, select: () -> Unit) {
    Surface(
        modifier = Modifier.size(68.dp).clip(CircleShape).clickable(onClick = select),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(digit, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

private enum class Page { HOME, CATEGORIES, ARCHIVED, SETTINGS, DETAIL }

@Composable
private fun LogyApp(
    viewModel: LogyViewModel,
    hasPin: Boolean,
    biometricAvailable: Boolean,
    biometricEnabled: Boolean,
    verifyPin: (String) -> Boolean,
    setPin: (String) -> Unit,
    removePin: () -> Unit,
    setBiometric: (Boolean) -> Unit
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle, viewModel) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.cloudSync.runWhileActive() }
    }
    var page by rememberSaveable { mutableStateOf(Page.HOME) }
    var selectedId by rememberSaveable { mutableLongStateOf(0L) }
    var pendingImport by remember { mutableStateOf<Uri?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    BackHandler(enabled = page != Page.HOME) { page = Page.HOME }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(viewModel.exportCsv()) } ?: error("Could not open the selected file.") }
                .onSuccess { snackbar.showSnackbar("Backup exported") }
                .onFailure { snackbar.showSnackbar(it.message ?: "Export failed") }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { pendingImport = it }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { outerPadding ->
        Box(Modifier.padding(outerPadding)) {
            AnimatedContent(targetState = page, label = "page") { target ->
                when (target) {
                    Page.HOME -> HomeScreen(
                        viewModel, openCategories = { page = Page.CATEGORIES },
                        openArchived = { page = Page.ARCHIVED },
                        openSettings = { page = Page.SETTINGS },
                        openEvent = { selectedId = it; page = Page.DETAIL }
                    )
                    Page.CATEGORIES -> CategoriesScreen(viewModel) { page = Page.HOME }
                    Page.ARCHIVED -> ArchivedEventsScreen(viewModel) { page = Page.HOME }
                    Page.SETTINGS -> SettingsScreen(
                        theme = viewModel.theme.collectAsStateWithLifecycle().value,
                        onTheme = viewModel::setTheme, goBack = { page = Page.HOME },
                        export = { exportLauncher.launch("logy-v2-backup.csv") },
                        import = { importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain")) },
                        hasPin = hasPin, biometricAvailable = biometricAvailable, biometricEnabled = biometricEnabled,
                        verifyPin = verifyPin, setPin = setPin, removePin = removePin, setBiometric = setBiometric,
                        cloudSync = viewModel.cloudSync
                    )
                    Page.DETAIL -> DetailScreen(selectedId, viewModel) { page = Page.HOME }
                }
            }
        }
    }

    pendingImport?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImport = null }, icon = { Icon(Icons.Outlined.Upload, null) },
            title = { Text("Restore this backup?") },
            text = {
                Text("This replaces every category, event, and log stored on this device. If you've linked this device to Cloud Sync, the replacement can sync to your other devices.")
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("Cancel") } },
            confirmButton = { Button(onClick = {
                pendingImport = null
                scope.launch {
                    runCatching { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { viewModel.importCsv(it) } ?: error("Could not open the selected file.") }
                        .onSuccess { snackbar.showSnackbar("Backup restored") }
                        .onFailure { snackbar.showSnackbar(it.message ?: "Import failed") }
                }
            }) { Text("Replace data") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun HomeScreen(viewModel: LogyViewModel, openCategories: () -> Unit, openArchived: () -> Unit, openSettings: () -> Unit, openEvent: (Long) -> Unit) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val allEntries by viewModel.allEntries.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val searchScope by viewModel.searchScope.collectAsStateWithLifecycle()
    var eventSort by rememberSaveable { mutableStateOf(EventSort.OLDEST_LOGGED) }
    var categoryFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var fromDate by rememberSaveable { mutableStateOf<Long?>(null) }
    var toDate by rememberSaveable { mutableStateOf<Long?>(null) }
    var choosingDates by remember { mutableStateOf(false) }
    var addingEvent by remember { mutableStateOf(false) }
    var loggingEventId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(categories, categoryFilter) {
        if (categories.isNotEmpty() && categoryFilter != null && categories.none { it.name == categoryFilter }) {
            categoryFilter = null
        }
    }
    val hasDateRange = fromDate != null && toDate != null
    val rangedLogs = remember(allEntries, fromDate, toDate) {
        if (!hasDateRange) allEntries else allEntries.filter { it.occurredAt in fromDate!!..toDate!! }
    }
    val periodStats = remember(rangedLogs) { rangedLogs.groupBy { it.eventId } }
    val searchText = query.trim()
    val searchingNotes = searchText.isNotEmpty() && searchScope.includesNotes
    val matchingLogs = remember(rangedLogs, searchText, searchingNotes) {
        if (searchingNotes) rangedLogs.filter { it.note.contains(searchText, ignoreCase = true) }.groupBy { it.eventId }
        else emptyMap()
    }
    val activeEvents = remember(events) { events.filterNot { it.archived } }
    val hasGoals = activeEvents.any { it.goalIntervalDays != null }
    val hasLogs = activeEvents.any { it.lastEntry != null }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(hasGoals, hasLogs, allEntries) {
        while (hasGoals || hasLogs) {
            now = System.currentTimeMillis()
            delay(if (hasGoals) 1_000 else 15_000)
        }
    }
    val entriesByEvent = remember(hasGoals, allEntries) {
        if (hasGoals) allEntries.groupBy { it.eventId } else emptyMap()
    }
    val activeEventIds = remember(activeEvents) { activeEvents.mapTo(mutableSetOf()) { it.id } }
    val filtered = remember(activeEvents, searchText, searchScope, matchingLogs, hasDateRange, periodStats, categoryFilter, eventSort) {
        val matchingEvents = activeEvents.filter { event ->
            val matchesText = searchScope.matches(event.name, searchText, matchingLogs.containsKey(event.id))
            val matchesDate = includeEventForDateRange(event, hasDateRange, periodStats.containsKey(event.id))
            matchesText && matchesDate
        }
        val resultBasedEvents = if (searchingNotes) applySearchResultTimestamps(matchingEvents, matchingLogs) else matchingEvents
        applyEventListOptions(resultBasedEvents, categoryFilter, eventSort)
    }
    val goals = remember(hasGoals, filtered, entriesByEvent, now) {
        if (!hasGoals) emptyMap() else buildMap {
            for (event in filtered) {
                eventGoalProgress(event, entriesByEvent[event.id].orEmpty(), now)?.let { put(event.id, it) }
            }
        }
    }
    val orderedEvents = remember(filtered, goals) {
        if (goals.isEmpty()) filtered else prioritizeDueEvents(filtered, goals)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { LogyTitle("Logy") },
                actions = {
                    IconButton(onClick = openCategories) { Icon(Icons.Outlined.Category, "Categories") }
                    IconButton(onClick = openArchived) { Icon(Icons.Outlined.Archive, "Archived events") }
                    IconButton(onClick = openSettings) { Icon(Icons.Outlined.Settings, "Settings") }
                }
            )
        },
        floatingActionButton = {
            AddAction("Event") { addingEvent = true }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            stickyHeader(key = "search") {
                Column(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(bottom = 4.dp)
                ) {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Outlined.Search, null) },
                        trailingIcon = { Row {
                            if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, "Clear search") }
                            IconButton(onClick = { choosingDates = true }) { Icon(Icons.Outlined.CalendarMonth, "Select date range", tint = if (hasDateRange) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                        } },
                        placeholder = { Text("Search", maxLines = 1) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = searchFieldColors()
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        EventSearchScope.entries.forEachIndexed { index, scope ->
                            SegmentedButton(
                                selected = searchScope == scope,
                                onClick = { viewModel.setSearchScope(scope) },
                                shape = SegmentedButtonDefaults.itemShape(index, EventSearchScope.entries.size),
                                icon = {},
                                label = { Text(scope.label) }
                            )
                        }
                    }
                }
            }
            item {
                if (hasDateRange) {
                    Surface(
                        modifier = Modifier.padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(Modifier.fillMaxWidth().padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${formatDate(fromDate!!)} – ${formatDate(toDate!!)}", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                            IconButton(onClick = { fromDate = null; toDate = null }) { Icon(Icons.Outlined.Close, "Clear date range") }
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = if (hasDateRange) 8.dp else 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(Modifier.weight(1f)) {
                        OutlinedButton(onClick = { sortMenuExpanded = true }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, contentPadding = PaddingValues(horizontal = 12.dp)) {
                            Text(eventSort.label, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(Icons.Outlined.ExpandMore, null, Modifier.size(18.dp))
                        }
                        DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                            EventSort.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = { eventSort = option; sortMenuExpanded = false }
                                )
                            }
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        OutlinedButton(onClick = { categoryMenuExpanded = true }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, contentPadding = PaddingValues(horizontal = 12.dp)) {
                            Text(categoryFilter ?: "All categories", Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(Icons.Outlined.ExpandMore, null, Modifier.size(18.dp))
                        }
                        DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("All categories") },
                                onClick = { categoryFilter = null; categoryMenuExpanded = false }
                            )
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = { categoryFilter = category.name; categoryMenuExpanded = false }
                                )
                            }
                        }
                    }
                }
            }
            if (filtered.isEmpty()) item { EmptyState(query.isNotBlank() || hasDateRange || categoryFilter != null) { addingEvent = true } }
            items(orderedEvents, key = { it.id }) { event ->
                val logs = periodStats[event.id].orEmpty()
                EventRow(
                    event = event, matches = matchingLogs[event.id].orEmpty(), searching = searchingNotes,
                    displayedLogCount = if (searchingNotes) matchingLogs[event.id].orEmpty().size else if (hasDateRange) logs.size else event.entryCount,
                    displayedDuration = if (hasDateRange) logs.sumOf { it.durationMinutes ?: 0 } else null,
                    periodSelected = hasDateRange,
                    goal = goals[event.id],
                    now = now,
                    open = { openEvent(event.id) }, addLog = { loggingEventId = event.id }
                )
            }
        }
    }

    if (addingEvent) EventDialog(
        categories = categories, initial = null, dismiss = { addingEvent = false },
        save = { event -> viewModel.saveEvent(event); addingEvent = false }
    )
    activeEvents.firstOrNull { it.id == loggingEventId }?.let { event ->
        EntryDialog(
            title = event.name,
            initial = null,
            existingEntries = allEntries.filter { it.eventId in activeEventIds },
            dismiss = { loggingEventId = null }
        ) { time, note, duration, active ->
            viewModel.addEntry(event.id, time, note, duration, active)
            loggingEventId = null
        }
    }
    if (choosingDates) DateRangeDialog(
        initialFrom = fromDate, initialTo = toDate, dismiss = { choosingDates = false },
        apply = { from, to -> fromDate = from; toDate = to; choosingDates = false }
    )
}

@Composable
private fun LogyTitle(title: String) {
    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun AddAction(label: String, onClick: () -> Unit) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        icon = { Icon(Icons.Outlined.Add, null) },
        text = { Text(label) },
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    )
}

@Composable
private fun searchFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedBorderColor = Color.Transparent
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventRow(
    event: EventSummary,
    matches: List<EventEntry>,
    searching: Boolean,
    displayedLogCount: Int,
    displayedDuration: Int?,
    periodSelected: Boolean,
    goal: EventGoalProgress?,
    now: Long,
    open: () -> Unit,
    addLog: () -> Unit
) {
    val goalStatus = goal?.status
    val dark = MaterialTheme.colorScheme.surface.luminance() < .5f
    val borderColor = when (goalStatus) {
        EventGoalStatus.RED -> if (dark) Color(0xFFFF777C) else Color(0xFFC62828)
        EventGoalStatus.ORANGE -> if (dark) Color(0xFFFFAB63) else Color(0xFFC45300)
        EventGoalStatus.YELLOW -> if (dark) Color(0xFFFFDC60) else Color(0xFF937000)
        null -> MaterialTheme.colorScheme.outlineVariant
    }
    val cardShape = MaterialTheme.shapes.large
    val statusSemantics = if (goalStatus == null) Modifier else Modifier.semantics {
        stateDescription = goalStatus.description
    }
    Column(
        Modifier.fillMaxWidth().clip(cardShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(if (goalStatus == null) 1.dp else 2.dp, borderColor, cardShape)
            .then(statusSemantics)
            .clickable(onClick = open)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(event.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                event.lastEntry?.let { timestamp ->
                    Row(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        event.lastActive?.let { active ->
                            Icon(
                                if (active) Icons.Outlined.Check else Icons.Outlined.Close,
                                contentDescription = if (active) "Active log" else "Inactive log",
                                modifier = Modifier.size(16.dp),
                                tint = if (active) {
                                    if (dark) Color(0xFF85D8A4) else Color(0xFF23663F)
                                } else MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            formatDateTime(timestamp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            FilledIconButton(
                onClick = addLog,
                colors = androidx.compose.material3.IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) { Icon(Icons.Outlined.Add, "Add log to ${event.name}") }
        }
        if (goal != null) {
            val remaining = goal.remainingMinutes
            val days = remaining / 1_440
            val hours = remaining / 60 % 24
            val minutes = remaining % 60
            val countdown = when {
                goal.remainingMillis < 0 -> "Log overdue"
                remaining == 0L -> "Log due now"
                days > 0 -> "Next log due in ${days}d ${hours}h ${minutes}m"
                hours > 0 -> "Next log due in ${hours}h ${minutes}m"
                else -> "Next log due in ${minutes}m"
            }
            Surface(
                modifier = Modifier.padding(top = 8.dp),
                shape = MaterialTheme.shapes.small,
                color = if (goalStatus == null) MaterialTheme.colorScheme.surfaceContainerHigh
                    else lerp(MaterialTheme.colorScheme.surfaceContainerLow, borderColor, .13f)
            ) {
                Row(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, null, Modifier.size(15.dp))
                    Text(countdown, style = MaterialTheme.typography.labelLarge)
                }
            }
            goal.remainingDurationMinutes?.let { remainingDuration ->
                Text(
                    if (remainingDuration == 0) "Duration goal met" else "${formatDuration(remainingDuration)} left to log",
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (!event.lastNote.isNullOrBlank() || event.lastDurationMinutes != null) {
            HorizontalDivider(Modifier.padding(top = 10.dp, bottom = 8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                if (!event.lastNote.isNullOrBlank()) {
                    Icon(Icons.Outlined.Description, null, Modifier.size(17.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        event.lastNote, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
                event.lastDurationMinutes?.let { minutes ->
                    Text(
                        formatDuration(minutes),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (searching && matches.isNotEmpty()) {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                matches.take(3).forEach { log ->
                    Text("• ${log.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(formatDateTime(log.occurredAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (matches.size > 3) Text("+${matches.size - 3} more matching logs", style = MaterialTheme.typography.labelSmall)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                LabelPill(event.category)
                Text(
                    when {
                        searching -> "$displayedLogCount matching ${if (displayedLogCount == 1) "log" else "logs"}"
                        periodSelected -> "$displayedLogCount logs • ${formatDuration(displayedDuration ?: 0)} total"
                        else -> "$displayedLogCount ${if (displayedLogCount == 1) "log" else "logs"}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(modifier = Modifier.clickable(onClickLabel = "Add log", onClick = addLog), shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Text(formatElapsed(event.lastEntry, now), Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun DateRangeDialog(initialFrom: Long?, initialTo: Long?, dismiss: () -> Unit, apply: (Long, Long) -> Unit) {
    var from by remember(initialFrom) { mutableStateOf(initialFrom) }
    var to by remember(initialTo) { mutableStateOf(initialTo) }
    val context = LocalContext.current
    fun pick(current: Long?, endOfDay: Boolean, selected: (Long) -> Unit) {
        val calendar = Calendar.getInstance().apply { timeInMillis = current ?: System.currentTimeMillis() }
        DatePickerDialog(context, { _, year, month, day ->
            calendar.set(year, month, day, if (endOfDay) 23 else 0, if (endOfDay) 59 else 0, if (endOfDay) 59 else 0)
            calendar.set(Calendar.MILLISECOND, if (endOfDay) 999 else 0)
            selected(calendar.timeInMillis)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }
    val valid = from != null && to != null && from!! <= to!!
    AlertDialog(
        onDismissRequest = dismiss, icon = { Icon(Icons.Outlined.CalendarMonth, null) }, title = { Text("Filter by date") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { pick(from, false) { from = it } }, modifier = Modifier.fillMaxWidth()) { Text(from?.let { "From: ${formatDate(it)}" } ?: "Select from date") }
            OutlinedButton(onClick = { pick(to, true) { to = it } }, modifier = Modifier.fillMaxWidth()) { Text(to?.let { "To: ${formatDate(it)}" } ?: "Select to date") }
            if (from != null && to != null && from!! > to!!) Text("The from date must be before the to date.", color = MaterialTheme.colorScheme.error)
        } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
        confirmButton = { Button(onClick = { apply(from!!, to!!) }, enabled = valid) { Text("Apply") } }
    )
}

@Composable
private fun LabelPill(text: String) {
    Surface(shape = RoundedCornerShape(5.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Text(text, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EmptyState(hasQuery: Boolean, onAdd: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(if (hasQuery) Icons.Outlined.Search else Icons.Outlined.Schedule, null, Modifier.size(42.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text(if (hasQuery) "Nothing found" else "Create your first event", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(if (hasQuery) "Try another event, category, or note" else "Keep the moments that matter within reach", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!hasQuery) { Spacer(Modifier.height(16.dp)); OutlinedButton(onClick = onAdd) { Text("Create event") } }
    }
}

private val swatches = listOf(0xFF8B7CF6, 0xFFEC6F8C, 0xFF00A98F, 0xFFFF9F43, 0xFF3D8BFF, 0xFF9B6B43)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventDialog(categories: List<EventCategory>, initial: TrackedEvent?, dismiss: () -> Unit, save: (TrackedEvent) -> Unit) {
    val choices = categories.ifEmpty { listOf(EventCategory("General")) }
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var category by remember(initial, choices) { mutableStateOf(initial?.category?.takeIf { value -> choices.any { it.name == value } } ?: choices.first().name) }
    var color by remember(initial) { mutableLongStateOf(initial?.color ?: swatches.first()) }
    var interval by remember(initial) { mutableStateOf(initial?.goalIntervalDays?.toString().orEmpty()) }
    var hours by remember(initial) { mutableStateOf(initial?.goalDurationMinutes?.div(60)?.toString().orEmpty()) }
    var minutes by remember(initial) { mutableStateOf(initial?.goalDurationMinutes?.rem(60)?.toString().orEmpty()) }
    val intervalDays = interval.toIntOrNull()?.takeIf { it > 0 }
    val durationSet = hours.isNotEmpty() || minutes.isNotEmpty()
    val duration = parseDurationMinutes(hours, minutes)?.takeIf { it > 0 }
    val validGoal = (interval.isEmpty() || intervalDays != null) &&
        (intervalDays == null || !durationSet || duration != null)
    var expanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(if (initial == null) "Create event" else "Edit event") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Event name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = category, onValueChange = {}, readOnly = true, label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    choices.forEach { item -> DropdownMenuItem(text = { Text(item.name) }, onClick = { category = item.name; expanded = false }) }
                }
            }
            Text("Accent color", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                swatches.forEach { item -> Box(Modifier.size(if (color == item) 42.dp else 34.dp).clip(CircleShape).background(Color(item)).clickable { color = item }) }
            }
            OutlinedTextField(
                interval, { interval = it.filter { digit -> digit in '0'..'9' } },
                label = { Text("Logging interval in days (optional)") },
                singleLine = true, isError = interval.isNotEmpty() && intervalDays == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            if (intervalDays != null) {
                Text("Minimum duration per interval (optional)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        hours, { hours = it.filter { digit -> digit in '0'..'9' } },
                        label = { Text("Hours") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        minutes, { minutes = it.filter { digit -> digit in '0'..'9' } },
                        label = { Text("Minutes") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (durationSet && duration == null) {
                    Text("Enter a positive duration within the supported range, or leave both fields blank.", color = MaterialTheme.colorScheme.error)
                }
            }
        } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    save((initial ?: TrackedEvent(name = name)).copy(
                        name = name, category = category, color = color,
                        goalIntervalDays = intervalDays,
                        goalDurationMinutes = if (intervalDays == null) null else duration
                    ))
                },
                enabled = name.isNotBlank() && validGoal
            ) { Text(if (initial == null) "Create" else "Save") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(id: Long, viewModel: LogyViewModel, goBack: () -> Unit) {
    val event by remember(id) { viewModel.event(id) }.collectAsStateWithLifecycle(initialValue = null)
    val entries by remember(id) { viewModel.entries(id) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val latestTimestamp = entries.firstOrNull()?.occurredAt
    var now by remember(id) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(latestTimestamp) {
        while (latestTimestamp != null) {
            now = System.currentTimeMillis()
            delay(15_000)
        }
    }
    val allEntries by viewModel.allEntries.collectAsStateWithLifecycle()
    val allEvents by viewModel.events.collectAsStateWithLifecycle()
    val activeEventIds = remember(allEvents) { allEvents.filterNot { it.archived }.mapTo(mutableSetOf()) { it.id } }
    val suggestionEntries = remember(allEntries, activeEventIds) { allEntries.filter { it.eventId in activeEventIds } }
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var query by rememberSaveable(id) { mutableStateOf("") }
    var adding by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<EventEntry?>(null) }
    var deletingEntry by remember { mutableStateOf<EventEntry?>(null) }
    var transfer by remember { mutableStateOf<LogTransfer?>(null) }
    var deletingEvent by remember { mutableStateOf(false) }
    val filtered = remember(entries, query) { if (query.isBlank()) entries else entries.filter { it.note.contains(query.trim(), true) }.take(5) }
    val destinations = remember(allEvents, id) {
        allEvents.filter { it.id != id }.sortedWith(compareBy<EventSummary>({ it.archived }, { it.name.lowercase() }, { it.id }))
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(
            title = { LogyTitle(event?.name ?: "Event") },
            navigationIcon = { IconButton(onClick = goBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") } },
            actions = {
                IconButton(onClick = { event?.let { current -> viewModel.setEventArchived(current.id, !current.archived); goBack() } }) {
                    Icon(if (event?.archived == true) Icons.Outlined.Unarchive else Icons.Outlined.Archive, if (event?.archived == true) "Restore event" else "Archive event")
                }
                IconButton(onClick = { editingEvent = true }) { Icon(Icons.Outlined.Edit, "Edit event") }
                IconButton(onClick = { deletingEvent = true }) { Icon(Icons.Outlined.Delete, "Delete event") }
            }
        ) },
        floatingActionButton = { AddAction("Log") { adding = true } },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            event?.let { current -> item {
                val colors = MaterialTheme.colorScheme
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = lerp(colors.surface, Color(current.color), .19f),
                        contentColor = colors.onSurface
                    )
                ) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Last logged", style = MaterialTheme.typography.labelLarge)
                        Text(formatElapsed(latestTimestamp, now), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("${entries.size} logs  •  ${current.category}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                current.goalIntervalDays?.let { days ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)
                    ) {
                        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Outlined.TrackChanges, null, tint = colors.primary)
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Logging goal", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (days == 1) "Log every day" else "Log every $days days",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                current.goalDurationMinutes?.let { minutes ->
                                    Text(
                                        "Log at least ${formatDuration(minutes)} per interval",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    trailingIcon = if (query.isNotEmpty()) {{ IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, "Clear") } }} else null,
                    placeholder = { Text("Search notes in this event") }, singleLine = true,
                    shape = MaterialTheme.shapes.medium, colors = searchFieldColors()
                )
            } }
            if (filtered.isEmpty()) item { EmptyHistory(hasQuery = query.isNotBlank()) { adding = true } }
            items(filtered, key = { it.id }) { entry ->
                EntryCard(
                    entry,
                    edit = { editingEntry = entry },
                    copy = { transfer = LogTransfer(entry, move = false) },
                    move = { transfer = LogTransfer(entry, move = true) },
                    delete = { deletingEntry = entry }
                )
            }
        }
    }

    if (adding) event?.let { current ->
        EntryDialog(current.name, null, suggestionEntries, { adding = false }) { time, note, duration, active ->
            viewModel.addEntry(id, time, note, duration, active)
            adding = false
        }
    }
    editingEntry?.let { entry ->
        EntryDialog("Edit log", entry, suggestionEntries, { editingEntry = null }) { time, note, duration, active ->
            viewModel.updateEntry(entry, time, note, duration, active)
            editingEntry = null
        }
    }
    transfer?.let { request ->
        TransferLogDialog(request, categories, destinations, dismiss = { transfer = null }) { destination ->
            transfer = null
            viewModel.transferEntry(request.entry, destination.id, request.move) { transferred ->
                val message = when {
                    !transferred -> "The log or destination is no longer available."
                    request.move -> "Log moved to ${destination.name}."
                    else -> "Log copied to ${destination.name}."
                }
                scope.launch { snackbar.showSnackbar(message) }
            }
        }
    }
    deletingEntry?.let { entry -> AlertDialog(
        onDismissRequest = { deletingEntry = null }, title = { Text("Delete this log?") },
        text = { Text("This log will be permanently removed. This action cannot be undone.") },
        dismissButton = { TextButton(onClick = { deletingEntry = null }) { Text("Cancel") } },
        confirmButton = { Button(onClick = { viewModel.deleteEntry(entry); deletingEntry = null }) { Text("Delete") } }
    ) }
    if (editingEvent) event?.let { current ->
        EventDialog(categories, current, { editingEvent = false }) { updated ->
            viewModel.saveEvent(updated)
            editingEvent = false
        }
    }
    if (deletingEvent) AlertDialog(
        onDismissRequest = { deletingEvent = false }, title = { Text("Delete this event?") },
        text = { Text("The event and its complete log history will be permanently removed.") },
        dismissButton = { TextButton(onClick = { deletingEvent = false }) { Text("Cancel") } },
        confirmButton = { Button(onClick = { event?.let(viewModel::deleteEvent); deletingEvent = false; goBack() }) { Text("Delete") } }
    )
}

@Composable
private fun TransferLogDialog(
    transfer: LogTransfer,
    categories: List<EventCategory>,
    destinations: List<EventSummary>,
    dismiss: () -> Unit,
    confirm: (EventSummary) -> Unit
) {
    var category by remember(transfer) { mutableStateOf<String?>(null) }
    var selectedId by remember(transfer) { mutableStateOf<Long?>(null) }
    val categoryOptions = remember(categories, destinations) {
        (categories.map { it.name } + destinations.map { it.category })
            .distinct().sortedWith(String.CASE_INSENSITIVE_ORDER)
    }
    val eligibleEvents = remember(destinations, category) {
        if (category == null) destinations else destinations.filter { it.category == category }
    }
    val selected = eligibleEvents.firstOrNull { it.id == selectedId }
    val action = if (transfer.move) "Move" else "Copy"
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("$action log to another event") },
        text = {
            if (destinations.isEmpty()) {
                Text("Create another event to use as the destination.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TransferDropdown(
                        label = "Category",
                        placeholder = "Search categories",
                        value = category ?: "All categories",
                        options = listOf<String?>(null) + categoryOptions,
                        optionLabel = { it ?: "All categories" },
                        emptyMessage = "No matching categories",
                        onSelect = { chosen ->
                            category = chosen
                            if (chosen != null && selected?.category != chosen) selectedId = null
                        }
                    )
                    TransferDropdown(
                        label = "Destination event",
                        placeholder = "Search events",
                        value = selected?.name.orEmpty(),
                        options = eligibleEvents,
                        optionLabel = { it.name },
                        optionDetail = { if (it.archived) "${it.category} · Archived" else it.category },
                        emptyMessage = if (eligibleEvents.isEmpty()) "No destination events in this category" else "No matching events",
                        onSelect = { selectedId = it.id }
                    )
                }
            }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
        confirmButton = { Button(onClick = { selected?.let(confirm) }, enabled = selected != null) { Text(action) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> TransferDropdown(
    label: String,
    placeholder: String,
    value: String,
    options: List<T>,
    optionLabel: (T) -> String,
    optionDetail: (T) -> String? = { null },
    emptyMessage: String,
    onSelect: (T) -> Unit
) {
    var query by remember { mutableStateOf<String?>(null) }
    val expanded = query != null
    val focusManager = LocalFocusManager.current
    val search = query.orEmpty().trim()
    val visibleOptions = if (search.isEmpty()) options
    else options.filter { optionLabel(it).contains(search, ignoreCase = true) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { query = if (it) "" else null }
    ) {
        OutlinedTextField(
            value = query ?: value,
            onValueChange = { query = it },
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            singleLine = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded,
                    modifier = Modifier.menuAnchor(MenuAnchorType.SecondaryEditable)
                )
            },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { query = null },
            modifier = Modifier.heightIn(max = 240.dp)
        ) {
            if (visibleOptions.isEmpty()) {
                DropdownMenuItem(text = { Text(emptyMessage) }, onClick = {}, enabled = false)
            }
            visibleOptions.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(optionLabel(option))
                            optionDetail(option)?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        }
                    },
                    onClick = {
                        onSelect(option)
                        query = null
                        focusManager.clearFocus()
                    }
                )
            }
        }
    }
}

private data class LogTransfer(val entry: EventEntry, val move: Boolean)

@Composable
private fun EmptyHistory(hasQuery: Boolean, add: () -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.fillMaxWidth().padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (hasQuery) "No matching notes" else "No logs yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(if (hasQuery) "Try another search" else "Add the first moment to this timeline", color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!hasQuery) { Spacer(Modifier.height(10.dp)); OutlinedButton(onClick = add) { Text("Add now") } }
        }
    }
}

@Composable
private fun EntryCard(entry: EventEntry, edit: () -> Unit, copy: () -> Unit, move: () -> Unit, delete: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().drawBehind {
        val x = 5.dp.toPx()
        val y = 23.dp.toPx()
        drawLine(colors.outlineVariant, Offset(x, 0f), Offset(x, size.height + 10.dp.toPx()), 1.dp.toPx())
        drawCircle(colors.surface, 5.dp.toPx(), Offset(x, y))
        drawCircle(colors.primary, 3.dp.toPx(), Offset(x, y))
    }) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(start = 18.dp),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, colors.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (entry.note.isNotBlank()) Text(entry.note, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    val timestamp = formatDateTime(entry.occurredAt)
                    val duration = entry.durationMinutes?.let(::formatDuration)
                    Text(
                        if (duration == null) timestamp else "$timestamp • $duration",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    if (!entry.active) {
                        Spacer(Modifier.height(4.dp))
                        LabelPill("Inactive")
                    }
                }
                IconButton(onClick = edit) { Icon(Icons.Outlined.Edit, "Edit log") }
                Box {
                    IconButton(onClick = { menuExpanded = true }) { Icon(Icons.Outlined.MoreVert, "More log actions") }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(text = { Text("Copy to another event") }, onClick = { menuExpanded = false; copy() })
                        DropdownMenuItem(text = { Text("Move to another event") }, onClick = { menuExpanded = false; move() })
                        DropdownMenuItem(text = { Text("Delete log") }, onClick = { menuExpanded = false; delete() })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryDialog(
    title: String,
    initial: EventEntry?,
    existingEntries: List<EventEntry>,
    dismiss: () -> Unit,
    save: (Long, String, Int?, Boolean) -> Unit
) {
    var note by remember(initial) {
        val value = initial?.note.orEmpty()
        mutableStateOf(TextFieldValue(value, selection = TextRange(value.length)))
    }
    var suggestionsExpanded by remember { mutableStateOf(false) }
    var timestamp by remember(initial) { mutableLongStateOf(initial?.occurredAt ?: System.currentTimeMillis()) }
    var hours by remember(initial) { mutableStateOf(initial?.durationMinutes?.div(60)?.toString().orEmpty()) }
    var minutes by remember(initial) { mutableStateOf(initial?.durationMinutes?.rem(60)?.toString().orEmpty()) }
    var active by remember(initial) { mutableStateOf(initial?.active ?: true) }
    val context = LocalContext.current
    val hoursFocus = remember { FocusRequester() }
    val minutesFocus = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val duration = parseDurationMinutes(hours, minutes)
    val suggestions = remember(existingEntries, note.text) { matchingNoteSuggestions(existingEntries, note.text) }
    fun chooseTime() {
        val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
        DatePickerDialog(context, { _, year, month, day ->
            TimePickerDialog(context, { _, hour, minute -> calendar.set(year, month, day, hour, minute, 0); timestamp = calendar.timeInMillis }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }
    AlertDialog(
        onDismissRequest = dismiss,
        title = {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Surface(
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = ::chooseTime, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(18.dp))
                        Text(formatDateTime(timestamp), Modifier.padding(start = 8.dp))
                    }
                    if (initial == null) {
                        IconButton(onClick = { timestamp = System.currentTimeMillis() }) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Use current date and time")
                        }
                    }
                }
            }
            ExposedDropdownMenuBox(
                expanded = suggestionsExpanded && suggestions.isNotEmpty(),
                onExpandedChange = { if (suggestions.isNotEmpty()) suggestionsExpanded = it }
            ) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it; suggestionsExpanded = true },
                    label = { Text("Note (optional)") },
                    minLines = 2,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { hoursFocus.requestFocus() }),
                    trailingIcon = if (suggestions.isNotEmpty()) {{ ExposedDropdownMenuDefaults.TrailingIcon(suggestionsExpanded) }} else null,
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = suggestionsExpanded && suggestions.isNotEmpty(), onDismissRequest = { suggestionsExpanded = false }) {
                    suggestions.forEach { suggestion ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(suggestion.note, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    suggestion.durationMinutes?.let { duration ->
                                        Text(formatDuration(duration), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            },
                            onClick = {
                                note = TextFieldValue(suggestion.note, selection = TextRange(suggestion.note.length))
                                hours = suggestion.durationMinutes?.div(60)?.toString().orEmpty()
                                minutes = suggestion.durationMinutes?.rem(60)?.toString().orEmpty()
                                suggestionsExpanded = false
                            }
                        )
                    }
                }
            }
            Text("Duration (optional)", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    hours, { hours = it.filter(Char::isDigit) }, label = { Text("Hours") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { minutesFocus.requestFocus() }),
                    modifier = Modifier.weight(1f).focusRequester(hoursFocus)
                )
                OutlinedTextField(
                    minutes, { minutes = it.filter(Char::isDigit) }, label = { Text("Minutes") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                    modifier = Modifier.weight(1f).focusRequester(minutesFocus)
                )
            }
            if (duration == null) {
                Text("The total duration is too large.", color = MaterialTheme.colorScheme.error)
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { active = !active }.padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = active, onCheckedChange = { active = it })
                Text("Active", fontWeight = FontWeight.SemiBold)
            }
        } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = { duration?.let { save(timestamp, note.text, it.takeIf { total -> total > 0 }, active) } },
                enabled = duration != null
            ) { Text("Save") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArchivedEventsScreen(viewModel: LogyViewModel, goBack: () -> Unit) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val archived = remember(events) { events.filter { it.archived }.sortedBy { it.name.lowercase() } }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { LogyTitle("Archived events") },
                navigationIcon = { IconButton(onClick = goBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (archived.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Archive, null, Modifier.size(42.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Text("No archived events", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Archived events can be restored here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(archived, key = { it.id }) { event ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(event.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${event.category} • ${event.entryCount} ${if (event.entryCount == 1) "log" else "logs"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { viewModel.setEventArchived(event.id, false) }) {
                            Icon(Icons.Outlined.Unarchive, "Restore event", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoriesScreen(viewModel: LogyViewModel, goBack: () -> Unit) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<EventCategory?>(null) }
    var deleting by remember { mutableStateOf<EventCategory?>(null) }
    Scaffold(
        topBar = { TopAppBar(title = { LogyTitle("Categories") }, navigationIcon = { IconButton(onClick = goBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") } }) },
        floatingActionButton = { AddAction("Category") { adding = true } }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    categories.forEachIndexed { index, category ->
                        if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 14.dp))
                        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(32.dp).clip(MaterialTheme.shapes.extraSmall).background(Color(category.color)))
                            Text(category.name, Modifier.weight(1f).padding(start = 14.dp), fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { editing = category }) { Icon(Icons.Outlined.Edit, "Edit category") }
                            if (category.name != "General") IconButton(onClick = { deleting = category }) { Icon(Icons.Outlined.Delete, "Delete category") }
                        }
                    }
                }
            }
        }
    }
    if (adding) CategoryDialog(null, { adding = false }) { name, color -> viewModel.addCategory(name, color); adding = false }
    editing?.let { category -> CategoryDialog(category, { editing = null }) { name, color -> viewModel.updateCategory(category.name, name, color); editing = null } }
    deleting?.let { category -> AlertDialog(
        onDismissRequest = { deleting = null }, title = { Text("Delete ${category.name}?") },
        text = { Text("Events in this category will move to General. No events or logs will be deleted.") },
        dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        confirmButton = { Button(onClick = { viewModel.deleteCategory(category); deleting = null }) { Text("Delete") } }
    ) }
}

@Composable
private fun CategoryDialog(initial: EventCategory?, dismiss: () -> Unit, save: (String, Long) -> Unit) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var color by remember(initial) { mutableLongStateOf(initial?.color ?: swatches.first()) }
    AlertDialog(
        onDismissRequest = dismiss, title = { Text(if (initial == null) "Create category" else "Edit category") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Category name") }, enabled = initial?.name != "General", singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Color", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { swatches.forEach { item -> Box(Modifier.size(if (color == item) 42.dp else 34.dp).clip(CircleShape).background(Color(item)).clickable { color = item }) } }
        } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
        confirmButton = { Button(onClick = { save(name, color) }, enabled = name.isNotBlank()) { Text("Save") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    theme: ThemeMode,
    onTheme: (ThemeMode) -> Unit,
    goBack: () -> Unit,
    export: () -> Unit,
    import: () -> Unit,
    hasPin: Boolean,
    biometricAvailable: Boolean,
    biometricEnabled: Boolean,
    verifyPin: (String) -> Boolean,
    setPin: (String) -> Unit,
    removePin: () -> Unit,
    setBiometric: (Boolean) -> Unit,
    cloudSync: CloudSync
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var downloadPercent by remember { mutableStateOf<Int?>(null) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var updateMessage by remember { mutableStateOf<String?>(null) }
    var managingPin by remember { mutableStateOf(false) }
    var removingPin by remember { mutableStateOf(false) }
    var awaitingInstallPermission by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && awaitingInstallPermission) {
                awaitingInstallPermission = false
                downloadedApk?.let { apk ->
                    if (context.packageManager.canRequestPackageInstalls()) {
                        runCatching { UpdateManager.install(context, apk) }
                            .onFailure { updateMessage = it.message ?: "Could not open the installer." }
                    } else {
                        updateMessage = "Allow installs from Logy to install the downloaded update."
                    }
                }
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    fun installOrRequest(apk: File) {
        if (context.packageManager.canRequestPackageInstalls()) {
            UpdateManager.install(context, apk)
        } else {
            context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")))
            awaitingInstallPermission = true
        }
    }

    Scaffold(topBar = { TopAppBar(title = { LogyTitle("Settings") }, navigationIcon = { IconButton(onClick = goBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") } }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                SettingsGroup("Appearance") {
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = mode == theme,
                                onClick = { onTheme(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                                icon = {}
                            ) { Text(mode.name.lowercase().replaceFirstChar(Char::uppercase)) }
                        }
                    }
                }
            }
            item { SettingsGroup("Security") {
                SettingsAction(
                    Icons.Outlined.Lock,
                    if (hasPin) "Change login PIN" else "Set login PIN",
                    "Use Logy's numeric keypad to enter a four-digit PIN"
                ) { managingPin = true }
                if (hasPin) {
                    Spacer(Modifier.height(10.dp))
                    Card(
                        Modifier.fillMaxWidth().clickable(enabled = biometricAvailable) { setBiometric(!biometricEnabled) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Fingerprint, null, tint = MaterialTheme.colorScheme.primary)
                            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                                Text("Biometric unlock", fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (biometricAvailable) "Use an enrolled device biometric instead of the PIN" else "No enrolled biometric is available",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Checkbox(
                                checked = biometricEnabled && biometricAvailable,
                                onCheckedChange = { setBiometric(it) },
                                enabled = biometricAvailable
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    SettingsAction(Icons.Outlined.Delete, "Remove login PIN", "Turn off PIN and biometric app lock") { removingPin = true }
                }
            } }
            item { SettingsGroup("Updates") {
                updateInfo?.let { update ->
                    Text("Logy ${update.version} is available", style = MaterialTheme.typography.bodyLarge)
                    if (downloading) {
                        val percent = downloadPercent
                        Text(if (percent == null) "Downloading…" else "Downloading… $percent%")
                        Spacer(Modifier.height(6.dp))
                        if (percent == null) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        } else {
                            LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
                        }
                    } else {
                        val cachedApk = downloadedApk?.takeIf { it.isFile }
                        Button(enabled = !checking, onClick = {
                            scope.launch {
                                updateMessage = null
                                try {
                                    val apk = cachedApk ?: run {
                                        downloading = true
                                        downloadPercent = if (update.sizeBytes > 0) 0 else null
                                        UpdateManager.download(context, update) { percent ->
                                            withContext(Dispatchers.Main) { downloadPercent = percent }
                                        }.also { downloadedApk = it }
                                    }
                                    installOrRequest(apk)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (error: Exception) {
                                    updateMessage = error.message ?: "Could not download or install the update."
                                } finally {
                                    downloading = false
                                }
                            }
                        }) { Text(if (cachedApk == null) "Download & install" else "Install update") }
                    }
                }
                SettingsAction(
                    Icons.Outlined.SystemUpdate,
                    if (checking) "Checking GitHub…" else "Check for updates",
                    "Check GitHub for a new release",
                    enabled = !checking && !downloading
                ) {
                    scope.launch {
                        checking = true
                        updateMessage = null
                        try {
                            val available = UpdateManager.check(context)
                            if (available != updateInfo) downloadedApk = null
                            updateInfo = available
                            if (available == null) updateMessage = "Logy is up to date."
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Exception) {
                            updateMessage = error.message ?: "Update check failed."
                        } finally {
                            checking = false
                        }
                    }
                }
                updateMessage?.let { Text(it, Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.primary) }
            } }
            item { SettingsGroup("Your data") {
                CloudSyncSettings(cloudSync)
                HorizontalDivider()
                SettingsAction(Icons.Outlined.Download, "Export CSV backup", "Save categories, events, logs, and durations", action = export)
                HorizontalDivider()
                SettingsAction(Icons.Outlined.Upload, "Import CSV backup", "Supports Logy v1, v2, and v2.2 backups", action = import)
            } }
            item {
                Text("Logy 5.2.1", Modifier.padding(12.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (managingPin) PinSetupDialog(
        changingExisting = hasPin,
        verifyPin = verifyPin,
        dismiss = { managingPin = false },
        save = { pin -> setPin(pin); managingPin = false }
    )
    if (removingPin) PinRemoveDialog(
        verifyPin = verifyPin,
        dismiss = { removingPin = false },
        remove = { removePin(); removingPin = false }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncSettings(cloudSync: CloudSync) {
    val status by cloudSync.status.collectAsStateWithLifecycle()
    var signingIn by remember { mutableStateOf(false) }
    LaunchedEffect(status.email) {
        if (status.email != null) signingIn = false
    }
    if (!status.configured) {
        Text("Cloud Sync", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text("Add Firebase configuration to enable sync.", style = MaterialTheme.typography.bodySmall)
        return
    }
    val email = status.email
    if (email == null) {
        SettingsAction(Icons.Outlined.CloudSync, "Cloud Sync", "Sign in to sync your events and logs") { signingIn = true }
        if (!signingIn) status.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    } else {
        Text("Cloud Sync", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text(email, style = MaterialTheme.typography.bodyMedium)
        status.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(onClick = cloudSync::syncNow, enabled = !status.busy) { Text("Sync now") }
            TextButton(onClick = cloudSync::signOut) { Text("Sign out") }
        }
    }
    if (signingIn && email == null) {
        var account by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        AlertDialog(
            title = { Text("Enable Cloud Sync") },
            onDismissRequest = { if (!status.busy) signingIn = false },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Sign in with your Firebase account to upload categories, events, and logs, and sync them across devices.")
                    OutlinedTextField(
                        value = account,
                        onValueChange = { account = it },
                        singleLine = true,
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        enabled = !status.busy
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        singleLine = true,
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        enabled = !status.busy
                    )
                    status.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            },
            dismissButton = {
                TextButton(onClick = { signingIn = false }, enabled = !status.busy) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        cloudSync.signIn(account, password)
                        password = ""
                    },
                    enabled = !status.busy && account.isNotBlank() && password.isNotEmpty()
                ) { Text("Sign in") }
            }
        )
    }
}

private enum class PinSetupStep { CURRENT, NEW, CONFIRM }

@Composable
private fun PinSetupDialog(
    changingExisting: Boolean,
    verifyPin: (String) -> Boolean,
    dismiss: () -> Unit,
    save: (String) -> Unit
) {
    var step by remember { mutableStateOf(if (changingExisting) PinSetupStep.CURRENT else PinSetupStep.NEW) }
    var input by remember { mutableStateOf("") }
    var firstPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val prompt = when (step) {
        PinSetupStep.CURRENT -> "Enter current PIN"
        PinSetupStep.NEW -> "Enter new four-digit PIN"
        PinSetupStep.CONFIRM -> "Confirm new PIN"
    }
    fun acceptDigit(digit: String) {
        if (input.length >= 4) return
        val next = input + digit
        input = next
        error = null
        if (next.length != 4) return
        when (step) {
            PinSetupStep.CURRENT -> {
                if (verifyPin(next)) { step = PinSetupStep.NEW; input = "" }
                else { input = ""; error = "Incorrect PIN" }
            }
            PinSetupStep.NEW -> { firstPin = next; step = PinSetupStep.CONFIRM; input = "" }
            PinSetupStep.CONFIRM -> {
                if (next == firstPin) save(next)
                else { input = ""; error = "PINs do not match. Try again." }
            }
        }
    }
    AlertDialog(
        onDismissRequest = dismiss,
        icon = { Icon(Icons.Outlined.Lock, null) },
        title = { Text(if (changingExisting) "Change login PIN" else "Set login PIN") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(prompt, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                PinDots(input.length)
                error?.let { Text(it, Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.error) }
                Spacer(Modifier.height(16.dp))
                PinKeypad(
                    addDigit = ::acceptDigit,
                    backspace = { input = input.dropLast(1); error = null }
                )
            }
        },
        confirmButton = { },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } }
    )
}

@Composable
private fun PinRemoveDialog(verifyPin: (String) -> Boolean, dismiss: () -> Unit, remove: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    fun acceptDigit(digit: String) {
        if (input.length >= 4) return
        val next = input + digit
        input = next
        error = null
        if (next.length == 4) {
            if (verifyPin(next)) remove() else { input = ""; error = "Incorrect PIN" }
        }
    }
    AlertDialog(
        onDismissRequest = dismiss,
        icon = { Icon(Icons.Outlined.Delete, null) },
        title = { Text("Remove login PIN?") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Enter the current PIN to turn off app lock.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                PinDots(input.length)
                error?.let { Text(it, Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.error) }
                Spacer(Modifier.height(16.dp))
                PinKeypad(
                    addDigit = ::acceptDigit,
                    backspace = { input = input.dropLast(1); error = null }
                )
            }
        },
        confirmButton = { },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun SettingsAction(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, enabled: Boolean = true, action: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable(enabled = enabled, onClick = action).padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
