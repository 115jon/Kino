package com.nuvio.app.features.trakt

import com.nuvio.app.features.addons.RawHttpResponse
import com.nuvio.app.features.tracking.TrackingRefreshIntent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TraktSyncResetTest {
    @AfterTest
    fun tearDown() {
        resetTraktSyncRepository(authenticated = false)
    }

    @Test
    fun aProfileFallbackLoadsTheNewProfileWithoutARegistryNotification() = runBlocking {
        val store = resetTraktSyncRepository()
        store.seed(syncedSnapshot(movies = listOf(shawshank)))
        store.seed(syncedSnapshot(shows = listOf(sugar)), profileId = 2)
        reloadTraktSyncRepository()

        store.profile = 2
        TraktSyncRepository.awaitLoaded()

        assertTrue(TraktSyncRepository.projection.value.watchedMovieIds.isEmpty())
        assertEquals(listOf(sugar), TraktSyncRepository.state.value.snapshot.watchedShows)
    }

    @Test
    fun lateDisconnectCannotClearAnotherAccountWithTheSameProfileNumber() = runBlocking {
        val store = resetTraktSyncRepository()
        val previous = TraktSyncRepository.currentSession()
        TraktSyncRepository.clearLocalState()
        store.seed(syncedSnapshot(movies = listOf(shawshank)))
        TraktSyncRepository.awaitLoaded()

        TraktSyncRepository.clearCurrentProfile(previous)

        assertEquals(listOf(shawshank), store.stored()?.watchedMovies)
        assertTrue("tt0111161" in TraktSyncRepository.projection.value.watchedMovieIds)
    }

    @Test
    fun refreshWaitingForAnOldLoadCannotSyncTheNextSession() = runBlocking {
        val remote = FakeTraktSyncRemote()
        val store = resetTraktSyncRepository(remote)
        val release = CompletableDeferred<Unit>()
        TraktSyncRepository.storage = object : TraktSyncPayloadStore by store {
            override fun load(profileId: Int): String? {
                runBlocking { release.await() }
                return null
            }
        }

        val pending = launch(start = CoroutineStart.UNDISPATCHED) {
            TraktSyncRepository.refresh(TrackingRefreshIntent.INVALIDATED)
        }
        TraktSyncRepository.clearLocalState()
        release.complete(Unit)
        pending.join()

        assertEquals(0, remote.activitiesCalls)
        assertNull(store.stored())
        assertTrue(TraktSyncRepository.projection.value.watchedMovieIds.isEmpty())
    }

    @Test
    fun clearingAnAccountDuringProjectionCannotRestoreItsHistoryOnReload() = runBlocking {
        val store = resetTraktSyncRepository()
        store.seed(syncedSnapshot())
        reloadTraktSyncRepository()
        val pending = launch(start = CoroutineStart.UNDISPATCHED) {
            TraktSyncRepository.commit(
                TraktMutationReceipt.HistoryAdded(
                    movies = listOf(shawshank.media),
                    watchedAtMs = ms("2026-12-09T10:00:00Z"),
                ),
            )
        }

        TraktSyncRepository.clearLocalState()
        pending.join()
        reloadTraktSyncRepository()

        assertTrue(TraktSyncRepository.projection.value.watchedMovieIds.isEmpty())
        assertNull(store.stored())
    }

    @Test
    fun lateScrobbleCannotMarkTheNextProfilesMovieWatched() = runBlocking {
        val store = resetTraktSyncRepository()
        val previousHeaders = TraktScrobbleRepository.authorizedHeaders
        val previousHttp = TraktScrobbleRepository.http
        try {
            TraktScrobbleRepository.authorizedHeaders = { emptyMap() }
            TraktScrobbleRepository.http = TraktWriteHttp { _, url, _, _ ->
                store.profile = 2
                store.seed(syncedSnapshot())
                reloadTraktSyncRepository()
                RawHttpResponse(200, "", url, """{"action":"scrobble"}""", emptyMap())
            }

            val movie = TraktScrobbleItem.Movie("Movie", null, TraktExternalIds(imdb = "tt0111161"))
            TraktScrobbleRepository.scrobbleStop(1, movie, 95f)

            assertEquals(2, store.profile)
            assertTrue(TraktSyncRepository.projection.value.watchedMovieIds.isEmpty())
            assertTrue(store.stored()!!.watchedMovies.isEmpty())
        } finally {
            TraktScrobbleRepository.authorizedHeaders = previousHeaders
            TraktScrobbleRepository.http = previousHttp
        }
    }

    @Test
    fun clearingAnAccountDuringProjectionCannotRestorePlayback() = runBlocking {
        val store = resetTraktSyncRepository()
        store.seed(syncedSnapshot())
        reloadTraktSyncRepository()
        val pending = launch(start = CoroutineStart.UNDISPATCHED) {
            TraktSyncRepository.commit(
                TraktMutationReceipt.PlaybackPaused(moviePlayback(7, shawshank, 40f, "2026-12-09T10:00:00Z")),
            )
        }

        TraktSyncRepository.clearLocalState()
        pending.join()

        assertTrue(store.playback.isEmpty())
        assertTrue(TraktSyncRepository.state.value.snapshot.playback.isEmpty())
    }
}
