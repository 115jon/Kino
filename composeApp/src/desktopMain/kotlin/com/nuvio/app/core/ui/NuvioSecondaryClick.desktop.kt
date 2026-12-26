package com.nuvio.app.core.ui

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondary
import androidx.compose.ui.input.pointer.onPointerEvent
import java.awt.event.KeyEvent

internal fun isSecondaryActionKey(key: Key, shift: Boolean): Boolean =
    key == Key.Menu || key.nativeKeyCode == KeyEvent.VK_CONTEXT_MENU || (key == Key.F10 && shift)

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun Modifier.nuvioSecondaryClick(onSecondaryClick: (() -> Unit)?): Modifier =
    if (onSecondaryClick != null) {
        onKeyEvent { event ->
            if (!isSecondaryActionKey(event.key, event.isShiftPressed)) return@onKeyEvent false
            if (event.type == KeyEventType.KeyDown) onSecondaryClick()
            true
        }.onPointerEvent(
            eventType = PointerEventType.Press,
            pass = PointerEventPass.Initial,
        ) { event ->
            if (event.button?.isSecondary == true) {
                event.changes.forEach { it.consume() }
                onSecondaryClick()
            }
        }
    } else {
        this
    }
