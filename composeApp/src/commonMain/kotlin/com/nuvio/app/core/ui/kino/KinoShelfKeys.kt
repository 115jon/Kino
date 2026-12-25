package com.nuvio.app.core.ui.kino

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import com.nuvio.app.core.ui.isDesktopPlatform

@Composable
internal fun Modifier.kinoShelfKeys(): Modifier {
    if (!isDesktopPlatform) return this
    val focusManager = LocalFocusManager.current
    return onKeyEvent { event ->
        val direction = when (event.key) {
            Key.DirectionLeft -> FocusDirection.Left
            Key.DirectionRight -> FocusDirection.Right
            else -> null
        }
        direction != null && event.type == KeyEventType.KeyDown && focusManager.moveFocus(direction)
    }
}
