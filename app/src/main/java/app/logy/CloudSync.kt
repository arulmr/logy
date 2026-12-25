package app.logy

import android.app.Application
import app.logy.data.CloudRecord
import app.logy.data.CloudStore
import app.logy.data.LogyDatabase
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Date

data class CloudSyncStatus(
    val configured: Boolean,
    val email: String?,
    val busy: Boolean = false,
    val message: String? = null
)

class CloudSync(application: Application, private val db: LogyDatabase, private val scope: CoroutineScope) {
    private val firebase = FirebaseApp.getApps(application).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
    private val auth = firebase?.let { FirebaseAuth.getInstance(it) }
    private val firestore by lazy {
        FirebaseFirestore.getInstance(requireNotNull(firebase)).apply {
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
                .build()
        }
    }
    private val store = CloudStore(db)
    private val requests = Channel<Unit>(Channel.CONFLATED)
    private val lock = Mutex()
    private val mutableStatus = MutableStateFlow(CloudSyncStatus(auth != null, auth?.currentUser?.email))
    val status = mutableStatus.asStateFlow()

    fun signIn(email: String, password: String) {
        val client = auth ?: return
        scope.launch {
            lock.withLock {
                if (client.currentUser != null) return@withLock
                mutableStatus.value = CloudSyncStatus(true, null, busy = true, message = "Signing in…")
                try {
                    val user = requireNotNull(client.signInWithEmailAndPassword(email.trim(), password).await().user)
                    val boundAccount = store.checkpoint()?.uid
                    if (boundAccount != null && boundAccount != user.uid) {
                        client.signOut()
                        mutableStatus.value = CloudSyncStatus(true, null, message = "Sign in with the Firebase account already linked to this device.")
                    } else {
                        mutableStatus.value = CloudSyncStatus(true, user.email, message = "Waiting to sync…")
                        syncNow()
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    client.signOut()
                    mutableStatus.value = CloudSyncStatus(true, null, message = "Sign-in failed. Check your credentials and connection.")
                }
            }
        }
    }

    fun signOut() {
        val client = auth ?: return
        scope.launch {
            lock.withLock {
                client.signOut()
                mutableStatus.value = CloudSyncStatus(true, null, message = "Cloud sync is off. Your local data is available offline.")
            }
        }
    }

    fun syncNow() { requests.trySend(Unit) }

    suspend fun runWhileActive() {
        if (auth == null) return
        coroutineScope {
            launch {
                db.invalidationTracker.createFlow("categories", "events", "entries", emitInitialState = false)
                    .collect { if (auth.currentUser != null) syncNow() }
            }
            while (isActive) {
                syncOnce()
                if (auth.currentUser == null) requests.receive()
                else withTimeoutOrNull(60_000) { requests.receive() }
            }
        }
    }

    private suspend fun syncOnce() = lock.withLock {
        val user = auth?.currentUser ?: return@withLock
        mutableStatus.value = CloudSyncStatus(true, user.email, busy = true, message = "Syncing…")
        try {
            val previous = store.checkpoint()
            check(previous == null || previous.uid == user.uid)
            val collection = firestore.collection("users").document(user.uid).collection("records")
            push(collection, store.pendingChanges())
            val query = if (previous == null || previous.milliseconds == 0L) collection else {
                collection.whereGreaterThanOrEqualTo("updatedAt", Timestamp(Date(previous.milliseconds)))
            }
            val documents = query.get(Source.SERVER).await().documents
            val incoming = documents.map { doc ->
                CloudRecord(doc.id, requireNotNull(doc.getString("version")), doc.getString("body"))
            }
            val latest = documents.maxOfOrNull { requireNotNull(it.getTimestamp("updatedAt")).toDate().time }
                ?: previous?.milliseconds ?: 0L
            store.applyRemote(user.uid, incoming, latest)
            val accepted = push(collection, store.stageChanges())
            mutableStatus.value = CloudSyncStatus(true, user.email, message = if (accepted) "Synced" else "Cloud changes detected. Sync will retry.")
        } catch (cancelled: CancellationException) {
            mutableStatus.value = CloudSyncStatus(true, user.email, message = "Waiting to sync…")
            throw cancelled
        } catch (error: Exception) {
            val message = when ((error as? FirebaseFirestoreException)?.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> "Sync denied. Check Firestore rules for this account."
                FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED -> "Firebase quota reached. Logy will retry later."
                FirebaseFirestoreException.Code.UNAVAILABLE, FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                    "Cloud unavailable. Local changes will sync when reconnected."
                else -> "Sync could not finish. Your data is available locally."
            }
            mutableStatus.value = CloudSyncStatus(true, user.email, message = message)
        }
    }

    // The pending version is durable in Room. Retrying after a disconnect or process
    // exit can acknowledge an already committed write without duplicating it.
    private suspend fun push(collection: CollectionReference, records: List<CloudRecord>): Boolean {
        var allAccepted = true
        for (chunk in records.chunked(8)) {
            val accepted = firestore.runTransaction { transaction ->
                val remoteVersions = chunk.associate { record ->
                    record.id to transaction.get(collection.document(record.id)).getString("version")
                }
                buildSet {
                    for (record in chunk) {
                        val remoteVersion = remoteVersions[record.id]
                        if (remoteVersion == record.pendingVersion) {
                            add(record.id)
                        } else if (remoteVersion == record.version) {
                            transaction.set(collection.document(record.id), mapOf(
                                "version" to requireNotNull(record.pendingVersion),
                                "body" to record.pendingBody,
                                "updatedAt" to FieldValue.serverTimestamp()
                            ))
                            add(record.id)
                        }
                    }
                }
            }.await()
            store.finishPush(chunk, accepted)
            if (accepted.size != chunk.size) allAccepted = false
        }
        return allAccepted
    }
}
