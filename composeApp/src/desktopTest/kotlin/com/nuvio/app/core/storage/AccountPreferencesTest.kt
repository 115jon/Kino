package com.nuvio.app.core.storage

import com.nuvio.app.core.sync.encodeSyncBoolean
import com.nuvio.app.desktop.DesktopPreferences
import com.nuvio.app.features.mdblist.MdbListSettingsStorage
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AccountPreferencesTest {
    @BeforeTest
    fun requireIsolatedPreferences() {
        check(java.io.File(System.getProperty("user.home")).name == "kino-test-home")
    }

    @Test
    fun accountWipeKeepsDeviceIdentityAndClearsAllProfiles() {
        val stores = listOf(
            "nuvio_binge_group_cache", "nuvio_card_depth_style", "nuvio_custom_poster_url",
            "nuvio_episode_shuffle", "nuvio_player_track_preferences", "torrent_settings",
        )
        val key = ProfileScopedKey.of("entry", 2)
        stores.forEach { DesktopPreferences.putString(it, key, "old account") }
        DesktopPreferences.putString("nuvio_sync_client_identity", "client", "device")

        PlatformLocalAccountDataCleaner.wipe()

        stores.forEach { assertNull(DesktopPreferences.getString(it, key), it) }
        assertEquals("device", DesktopPreferences.getString("nuvio_sync_client_identity", "client"))
    }

    @Test
    fun heroRatingPreferenceMigratesAndRoundTripsThroughMobileSync() {
        val storage = MdbListSettingsStorage
        storage.replaceFromSyncPayload(buildJsonObject {})
        DesktopPreferences.putBoolean("nuvio_mdblist_settings", ProfileScopedKey.of("show_on_hero"), true)
        fun payload(value: Boolean) = buildJsonObject { put("mdblist_show_on_hero", encodeSyncBoolean(value)) }

        assertEquals(payload(true), storage.exportToSyncPayload())
        storage.replaceFromSyncPayload(payload(false))
        assertEquals(false, storage.loadShowOnHero())
        assertEquals(payload(false), storage.exportToSyncPayload())
        storage.replaceFromSyncPayload(buildJsonObject {})
        assertNull(storage.loadShowOnHero())
    }
}
