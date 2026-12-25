package com.nuvio.app.core.ui

import com.nuvio.app.core.ui.kino.KinoInputModality
import com.nuvio.app.isWindowsPlatform
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.ptr.IntByReference
import java.awt.AWTEvent
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent

private const val GetClientAreaAnimation = 0x1042

private val navigationKeys = setOf(
    KeyEvent.VK_TAB,
    KeyEvent.VK_UP,
    KeyEvent.VK_DOWN,
    KeyEvent.VK_LEFT,
    KeyEvent.VK_RIGHT,
)

private interface MotionUser32Library : Library {
    fun SystemParametersInfoW(action: Int, parameter: Int, value: IntByReference, update: Int): Boolean
}

internal fun installKinoInputModality(): AutoCloseable {
    val toolkit = Toolkit.getDefaultToolkit()
    val listener = AWTEventListener { event ->
        when {
            event is KeyEvent && event.id == KeyEvent.KEY_PRESSED && event.keyCode in navigationKeys ->
                KinoInputModality.keyboard = true
            event is MouseEvent && event.id == MouseEvent.MOUSE_PRESSED ->
                KinoInputModality.keyboard = false
        }
    }
    toolkit.addAWTEventListener(listener, AWTEvent.KEY_EVENT_MASK or AWTEvent.MOUSE_EVENT_MASK)
    return AutoCloseable { toolkit.removeAWTEventListener(listener) }
}

internal fun systemReducedMotion(): Boolean {
    if (!isWindowsPlatform()) return false
    return runCatching {
        val enabled = IntByReference(1)
        val read = Native.load("user32", MotionUser32Library::class.java)
            .SystemParametersInfoW(GetClientAreaAnimation, 0, enabled, 0)
        read && enabled.value == 0
    }.getOrDefault(false)
}
