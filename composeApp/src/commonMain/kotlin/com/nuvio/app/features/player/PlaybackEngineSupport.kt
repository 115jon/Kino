package com.nuvio.app.features.player

import com.nuvio.app.core.ui.isDesktopPlatform
import com.nuvio.app.isIos

internal val supportsPlaybackEngineSwitch: Boolean
    get() = !isDesktopPlatform && !isIos

internal val PlayerSettingsUiState.engineFailoverEnabled: Boolean
    get() = supportsPlaybackEngineSwitch && autoSwitchPlaybackEngineOnError
