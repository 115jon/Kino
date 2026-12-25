package com.nuvio.app

import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import co.touchlab.kermit.Logger
import com.nuvio.app.core.diagnostics.CrashReporter
import com.nuvio.app.core.diagnostics.DesktopRendererInfo
import com.nuvio.app.core.logging.initializeDesktopAppLogging
import com.nuvio.app.core.ui.installKinoInputModality
import com.nuvio.app.core.ui.kino.LocalKinoReducedMotion
import com.nuvio.app.core.ui.systemReducedMotion
import com.nuvio.app.features.player.prewarmDesktopPlaybackBackend
import com.nuvio.app.features.player.compose.configureWindowsComposeVideoRenderApi
import com.nuvio.app.features.player.compose.configureWindowsVideoSurfaceSelection
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.app_logo
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import java.awt.Dimension
import java.awt.Frame
import java.awt.EventQueue
import kotlinx.coroutines.delay

private val DesktopMinimumInteractiveSize = 40.dp
private const val RendererInfoCaptureDelayMs = 3_000L
private val singleInstanceLogger = Logger.withTag("DesktopSingleInstance")

internal fun restoredDesktopWindowState(extendedState: Int): Int =
    extendedState and Frame.ICONIFIED.inv()

internal fun shouldStartDesktopApplication(instanceLaunch: DesktopInstanceLaunch?): Boolean =
    instanceLaunch == null || instanceLaunch is DesktopInstanceLaunch.Primary

private fun activateDesktopWindow(window: ComposeWindow) {
    EventQueue.invokeLater {
        if (!window.isDisplayable) return@invokeLater
        if (!window.isVisible) window.isVisible = true
        window.extendedState = restoredDesktopWindowState(window.extendedState)
        window.toFront()
        window.requestFocus()
    }
}

private fun configureMacOsNativeAppearance() {
    val osName = System.getProperty("os.name")?.lowercase() ?: return
    if (!osName.contains("mac")) return
    System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua")
}

private fun configureComposeInterop() {
    val blendingOverride = System.getProperty("kino.compose-interop-blending")
    System.setProperty(
        "compose.interop.blending",
        blendingOverride ?: (!isWindowsPlatform()).toString(),
    )
}

private fun configureWindowsPresentationCompatibility() {
    if (!isWindowsPlatform()) return
    if (System.getProperty("skiko.vsync.enabled") == null) {
        System.setProperty("skiko.vsync.enabled", "true")
    }
    if (System.getProperty("skiko.rendering.windows.waitForFrameVsyncOnRedrawImmediately") == null) {
        System.setProperty("skiko.rendering.windows.waitForFrameVsyncOnRedrawImmediately", "true")
    }
}

fun main() {
    configureWindowsAppUserModelId()
    configureWindowsCaptureCompatibility()
    configureMacOsNativeAppearance()
    System.setProperty("java.net.preferIPv4Stack", "true")
    configureWindowsVideoSurfaceSelection()
    configureComposeInterop()
    configureWindowsPresentationCompatibility()
    configureWindowsComposeVideoRenderApi()
    initializeDesktopAppLogging()
    val activationRelay = DesktopActivationRelay()
    val instanceLaunch = if (isWindowsPlatform()) {
        DesktopSingleInstanceCoordinator.acquire(onActivation = activationRelay::requestActivation)
    } else {
        null
    }
    when (instanceLaunch) {
        is DesktopInstanceLaunch.Secondary -> {
            if (instanceLaunch.activationDelivered) {
                singleInstanceLogger.i { "Kino is already running; activated the existing window" }
            } else {
                singleInstanceLogger.w { "Kino is already running, but its window could not be activated" }
            }
        }
        is DesktopInstanceLaunch.Unavailable -> {
            singleInstanceLogger.e { "Single-instance coordination is unavailable: ${instanceLaunch.reason}" }
        }
        else -> Unit
    }
    if (!shouldStartDesktopApplication(instanceLaunch)) return
    CrashReporter.start()
    val instanceCoordinator = (instanceLaunch as? DesktopInstanceLaunch.Primary)?.coordinator

    try {
        application {
            val windowState = rememberWindowState(width = 1280.dp, height = 800.dp)
            Window(
                state = windowState,
                onCloseRequest = ::exitApplication,
                title = "Kino",
                icon = painterResource(Res.drawable.app_logo),
            ) {
                DesktopWindowChrome(window)

                DisposableEffect(window) {
                    val activationSubscription = activationRelay.attach {
                        activateDesktopWindow(window)
                    }
                    val vrrCompatibility = installWindowsVrrCompatibility(window)
                    val compositorClockPacing = installWindowsCompositorClockPacing(window)
                    val inputModality = installKinoInputModality()
                    window.minimumSize = Dimension(960, 640)
                    onDispose {
                        activationSubscription.close()
                        vrrCompatibility?.close()
                        compositorClockPacing?.close()
                        inputModality.close()
                    }
                }

                LaunchedEffect(Unit) {
                    prewarmDesktopPlaybackBackend()
                }

                LaunchedEffect(window) {
                    delay(RendererInfoCaptureDelayMs)
                    DesktopRendererInfo.capture(window)
                }

                val reducedMotion = remember { systemReducedMotion() }
                CompositionLocalProvider(
                    LocalMinimumInteractiveComponentSize provides DesktopMinimumInteractiveSize,
                    LocalKinoReducedMotion provides reducedMotion,
                ) {
                    App()
                }
            }
        }
    } finally {
        instanceCoordinator?.close()
    }
}
