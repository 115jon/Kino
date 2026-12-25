package com.nuvio.app.features.settings

internal actual object AppIconPlatform {
    actual val requiresCloseConfirmation: Boolean = false

    actual fun loadSelectedIconKey(): String? = null

    actual fun saveSelectedIconKey(key: String) = Unit

    actual fun currentIconName(): String? = null

    actual suspend fun activateIcon(name: String?): Boolean = false
}
