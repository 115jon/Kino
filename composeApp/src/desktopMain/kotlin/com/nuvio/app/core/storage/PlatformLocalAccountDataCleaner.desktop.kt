package com.nuvio.app.core.storage

import com.nuvio.app.desktop.DesktopPreferences

internal actual object PlatformLocalAccountDataCleaner {
    private val preferenceNames = accountPreferenceNames + "nuvio_episode_shuffle"

    actual fun wipe() {
        preferenceNames.forEach(DesktopPreferences::clearNode)
    }
}
