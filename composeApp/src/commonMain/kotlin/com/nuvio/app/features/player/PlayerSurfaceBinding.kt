package com.nuvio.app.features.player

internal val PlayerScreenRuntime.surfaceSourceUrl: String?
    get() = if (activeTorrentInfoHash != null) p2pResolvedSourceUrl else activeSourceUrl

internal val PlayerScreenRuntime.controllerMatchesSurface: Boolean
    get() = playerControllerSourceUrl != null &&
        playerControllerSourceUrl == surfaceSourceUrl &&
        playerControllerSourceIdentityKey == activeSourceIdentityKey &&
        playerControllerSourceAttemptToken == activeSourceAttemptToken

internal fun PlayerScreenRuntime.acceptsSurfaceCallback(
    url: String,
    identity: String?,
    attempt: Long,
    requireController: Boolean,
): Boolean = isCurrentPlayerSurfaceAttempt(
    currentSurfaceSourceUrl = surfaceSourceUrl,
    surfaceSourceUrl = url,
    currentSourceIdentityKey = activeSourceIdentityKey,
    surfaceSourceIdentityKey = identity,
    currentAttemptToken = activeSourceAttemptToken,
    surfaceAttemptToken = attempt,
) && (!requireController || controllerMatchesSurface)
