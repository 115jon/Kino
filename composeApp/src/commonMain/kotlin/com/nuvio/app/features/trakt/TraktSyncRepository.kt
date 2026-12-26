package com.nuvio.app.features.trakt

import co.touchlab.kermit.Logger
import com.nuvio.app.features.profiles.ProfileRepository
import com.nuvio.app.features.tracking.TrackingProfileStore
import com.nuvio.app.features.tracking.TrackingProviderId
import com.nuvio.app.features.tracking.TrackingProviderRegistry
import com.nuvio.app.features.tracking.TrackingRefreshGate
import com.nuvio.app.features.tracking.TrackingRefreshIntent
import kotlinx.coroutines.CancellationException
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal class TraktSyncSession(
    val profileId: Int,
    val generation: Long,
    val storage: TraktSyncPayloadStore,
)

internal object TraktSyncRepository : TrackingProfileStore {
    override val providerId: TrackingProviderId = TrackingProviderId.TRAKT

    private val log = Logger.withTag("TraktSync")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val snapshotMutex = Mutex()
    private val refreshGate = TrackingRefreshGate()
    internal var engine = TraktSyncEngine(TraktApiSyncRemote(), TraktPlatformClock::nowEpochMs)
    internal var isAuthenticated: () -> Boolean = {
        TraktAuthRepository.ensureLoaded()
        TraktAuthRepository.isAuthenticated.value
    }
    internal var storage: TraktSyncPayloadStore = PlatformTraktSyncPayloadStore
    internal var activeProfileId: () -> Int = { ProfileRepository.activeProfileId }
    internal var now: () -> Long = TraktPlatformClock::nowEpochMs

    private val _state = MutableStateFlow(TraktSyncState())
    private val _projection = MutableStateFlow(TraktSnapshotProjection.Empty)
    val state: StateFlow<TraktSyncState> = _state.asStateFlow()
    val projection: StateFlow<TraktSnapshotProjection> = _projection.asStateFlow()

    private val sessionLock = SynchronizedObject()
    private var activeSession: TraktSyncSession? = null
    private var loadJob: Job? = null
    private var profileGeneration = 0L

    init {
        TrackingProviderRegistry.registerProfileStore(this)
        scope.launch {
            while (true) {
                delay(TRAKT_AUTOMATIC_REFRESH_INTERVAL_MS)
                try {
                    refresh(TrackingRefreshIntent.AUTOMATIC)
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    log.w { "Periodic Trakt sync failed: ${error.message}" }
                }
            }
        }
    }

    internal fun currentSession(): TraktSyncSession = synchronized(sessionLock) {
        val profileId = activeProfileId()
        val previous = activeSession
        if (previous != null && previous.profileId != profileId) resetSession()
        activeSession ?: TraktSyncSession(profileId, profileGeneration, storage).also { activeSession = it }
    }

    private fun isCurrentLocked(session: TraktSyncSession): Boolean =
        session === activeSession && session.profileId == activeProfileId()

    internal fun isCurrent(session: TraktSyncSession): Boolean = synchronized(sessionLock) {
        isCurrentLocked(session)
    }

    private fun <T> withCurrent(session: TraktSyncSession, block: () -> T): T? = synchronized(sessionLock) {
        if (isCurrentLocked(session)) block() else null
    }

    fun ensureLoaded() {
        startLoad(currentSession())
    }

    private fun startLoad(session: TraktSyncSession): Job? = withCurrent(session) {
        if (_state.value.hasLoaded) null
        else loadJob ?: scope.launch { load(session) }.also { loadJob = it }
    }

    internal suspend fun awaitLoaded(session: TraktSyncSession = currentSession()) {
        startLoad(session)?.join()
    }

    private suspend fun load(session: TraktSyncSession) {
        val persisted = session.storage.load(session.profileId)
            ?.trim()
            ?.takeIf(String::isNotEmpty)
            ?.let { payload ->
                runCatching { json.decodeFromString<TraktSyncSnapshot>(payload) }
                    .onFailure { error -> log.w { "Failed to parse Trakt sync snapshot: ${error.message}" } }
                    .getOrNull()
            }
        val playback = persisted?.let { stored ->
            session.storage.loadPlayback(session.profileId)
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?.let { payload ->
                    runCatching { json.decodeFromString<TraktStoredPlayback>(payload) }
                        .onFailure { error -> log.w { "Failed to parse Trakt playback: ${error.message}" } }
                        .getOrNull()
                }
                ?.takeIf { it.storageRevision == stored.storageRevision }
        }
        val snapshot = playback?.let { stored ->
            persisted?.copy(
                playback = stored.playback,
                activities = stored.activities,
                lastSyncedAtEpochMs = stored.lastSyncedAtEpochMs,
                lastCheckedAtEpochMs = stored.lastCheckedAtEpochMs,
            )
        } ?: persisted ?: TraktSyncSnapshot()
        val projection = TraktSnapshotProjection.create(snapshot)
        withCurrent(session) {
            _projection.value = projection
            _state.value = TraktSyncState(snapshot = snapshot, hasLoaded = true)
        }
    }

    fun refreshAsync(intent: TrackingRefreshIntent, session: TraktSyncSession = currentSession()) {
        scope.launch { refresh(intent, session) }
    }

    suspend fun refresh(intent: TrackingRefreshIntent, session: TraktSyncSession = currentSession()) {
        awaitLoaded(session)
        if (!isCurrent(session)) return
        refreshGate.runIfNeeded(
            profileGeneration = session.generation,
            shouldRun = {
                val current = _state.value
                isCurrent(session) &&
                    isAuthenticated() &&
                    shouldRunTraktRefresh(
                        intent = intent,
                        lastCheckedAtEpochMs = current.snapshot.lastCheckedAtEpochMs,
                        nowEpochMs = now(),
                        failedAtEpochMs = current.failedAtEpochMs,
                    )
            },
        ) {
            refreshSnapshot(session)
        }
    }

    internal suspend fun commit(receipt: TraktMutationReceipt, session: TraktSyncSession = currentSession()) {
        awaitLoaded(session)
        snapshotMutex.withLock {
            val current = withCurrent(session) { _state.value } ?: return@withLock
            val snapshot = current.snapshot.applyReceipt(receipt)
            if (snapshot == current.snapshot) return@withLock
            storeAndPublish(session, current.snapshot, current.copy(snapshot = snapshot))
        }
    }

    private suspend fun refreshSnapshot(session: TraktSyncSession) = snapshotMutex.withLock {
        val previous = withCurrent(session) {
            _state.value.also { _state.value = it.copy(isLoading = true) }
        } ?: return@withLock
        val result = try {
            engine.synchronize(previous.snapshot)
        } catch (error: CancellationException) {
            withCurrent(session) { _state.value = previous }
            throw error
        } catch (error: Throwable) {
            log.w { "Trakt sync failed: ${error.message}" }
            withCurrent(session) {
                _state.value = previous.copy(
                    isLoading = false,
                    hasLoaded = true,
                    errorMessage = error.message ?: "Unable to sync Trakt",
                    failedAtEpochMs = now(),
                )
            }
            return@withLock
        }
        storeAndPublish(session, previous.snapshot, TraktSyncState(snapshot = result, hasLoaded = true))
    }

    private suspend fun projectionFor(previous: TraktSyncSnapshot, next: TraktSyncSnapshot): TraktSnapshotProjection =
        when {
            !next.hasSameListsAs(previous) -> buildProjection(next)
            next.playback === previous.playback -> _projection.value
            else -> withContext(Dispatchers.Default) { _projection.value.withUpdatedPlayback(next) }
        }

    @OptIn(ExperimentalUuidApi::class)
    private suspend fun storeAndPublish(session: TraktSyncSession, previous: TraktSyncSnapshot, next: TraktSyncState) {
        if (!isCurrent(session)) return
        val projection = projectionFor(previous, next.snapshot)
        val full = !next.snapshot.hasSameListsAs(previous)
        val stored = next.snapshot.copy(storageRevision = if (full) Uuid.random().toString() else previous.storageRevision)
        val payload = when {
            full -> encode(stored)
            stored.playback != previous.playback || stored.activities != previous.activities -> encodePlayback(stored)
            else -> null
        }
        withCurrent(session) {
            if (payload != null) {
                if (full) session.storage.save(session.profileId, payload)
                else session.storage.savePlayback(session.profileId, payload)
            }
            _projection.value = projection
            _state.value = next.copy(snapshot = stored)
        }
    }

    private suspend fun encodePlayback(stored: TraktSyncSnapshot): String = withContext(Dispatchers.Default) {
        json.encodeToString(
            TraktStoredPlayback(
                storageRevision = stored.storageRevision,
                playback = stored.playback,
                activities = stored.activities,
                lastSyncedAtEpochMs = stored.lastSyncedAtEpochMs,
                lastCheckedAtEpochMs = stored.lastCheckedAtEpochMs,
            ),
        )
    }

    private fun TraktSyncSnapshot.hasSameListsAs(previous: TraktSyncSnapshot): Boolean =
        previous.isInitialized &&
            isInitialized &&
            schemaVersion == previous.schemaVersion &&
            watchedMovies === previous.watchedMovies &&
            watchedShows === previous.watchedShows &&
            droppedShows === previous.droppedShows &&
            ratings === previous.ratings

    private suspend fun buildProjection(snapshot: TraktSyncSnapshot): TraktSnapshotProjection =
        withContext(Dispatchers.Default) { TraktSnapshotProjection.create(snapshot) }

    private suspend fun encode(snapshot: TraktSyncSnapshot): String =
        withContext(Dispatchers.Default) { json.encodeToString(snapshot) }

    private fun resetSession(clearedProfile: Int? = null) {
        profileGeneration += 1L
        activeSession = clearedProfile?.let { TraktSyncSession(it, profileGeneration, storage) }
        loadJob = null
        _projection.value = TraktSnapshotProjection.Empty
        _state.value = TraktSyncState(hasLoaded = clearedProfile != null)
    }

    override fun onProfileChanged() {
        synchronized(sessionLock) { resetSession() }
        ensureLoaded()
    }

    fun clearCurrentProfile(session: TraktSyncSession = currentSession()) {
        withCurrent(session) {
            try {
                session.storage.save(session.profileId, "")
            } finally {
                resetSession(clearedProfile = session.profileId)
            }
        }
    }

    override fun clearLocalState() {
        synchronized(sessionLock) {
            try {
                storage.save(activeProfileId(), "")
            } finally {
                resetSession()
            }
        }
    }

    override fun removeStoredProfile(profileId: Int) {
        synchronized(sessionLock) {
            if (activeSession?.profileId == profileId) resetSession()
            TraktSyncStorage.removeProfile(profileId)
        }
    }
}

internal interface TraktSyncPayloadStore {
    fun load(profileId: Int): String?
    fun save(profileId: Int, payload: String)
    fun loadPlayback(profileId: Int): String?
    fun savePlayback(profileId: Int, payload: String)
}

private object PlatformTraktSyncPayloadStore : TraktSyncPayloadStore {
    override fun load(profileId: Int): String? = TraktSyncStorage.loadPayload(profileId)

    override fun save(profileId: Int, payload: String) {
        TraktSyncStorage.savePayload(profileId, payload)
    }

    override fun loadPlayback(profileId: Int): String? = TraktSyncStorage.loadPlayback(profileId)

    override fun savePlayback(profileId: Int, payload: String) {
        TraktSyncStorage.savePlayback(profileId, payload)
    }
}

@Serializable
private data class TraktStoredPlayback(
    val storageRevision: String? = null,
    val playback: List<TraktSyncPlayback> = emptyList(),
    val activities: TraktSyncActivities? = null,
    val lastSyncedAtEpochMs: Long? = null,
    val lastCheckedAtEpochMs: Long? = null,
)
