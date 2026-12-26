package com.nuvio.app.features.trakt

import com.nuvio.app.core.storage.ProfileScopedKey
import com.nuvio.app.desktop.DesktopPreferences

internal actual object TraktSyncStorage {
    private const val syncName = "nuvio_trakt_sync"
    private const val payloadKey = "trakt_sync_snapshot"
    private const val playbackKey = "trakt_sync_playback"
    private const val mappingsName = "nuvio_trakt_episode_mappings"
    private const val mappingsKey = "trakt_episode_mappings"

    actual fun loadPayload(profileId: Int): String? =
        DesktopPreferences.getString(syncName, ProfileScopedKey.of(payloadKey, profileId))

    actual fun savePayload(profileId: Int, payload: String) {
        DesktopPreferences.putString(syncName, ProfileScopedKey.of(payloadKey, profileId), payload)
        DesktopPreferences.remove(syncName, ProfileScopedKey.of(playbackKey, profileId))
    }

    actual fun loadPlayback(profileId: Int): String? =
        DesktopPreferences.getString(syncName, ProfileScopedKey.of(playbackKey, profileId))

    actual fun savePlayback(profileId: Int, payload: String) {
        DesktopPreferences.putString(syncName, ProfileScopedKey.of(playbackKey, profileId), payload)
    }

    actual fun loadEpisodeMappings(profileId: Int): String? =
        DesktopPreferences.getString(mappingsName, ProfileScopedKey.of(mappingsKey, profileId))

    actual fun saveEpisodeMappings(profileId: Int, payload: String) {
        DesktopPreferences.putString(mappingsName, ProfileScopedKey.of(mappingsKey, profileId), payload)
    }

    actual fun removeProfile(profileId: Int) {
        DesktopPreferences.remove(syncName, ProfileScopedKey.of(payloadKey, profileId))
        DesktopPreferences.remove(syncName, ProfileScopedKey.of(playbackKey, profileId))
        DesktopPreferences.remove(mappingsName, ProfileScopedKey.of(mappingsKey, profileId))
    }
}
