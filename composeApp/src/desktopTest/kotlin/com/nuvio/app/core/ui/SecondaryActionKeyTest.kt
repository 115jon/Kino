package com.nuvio.app.core.ui

import androidx.compose.ui.input.key.Key
import java.awt.event.KeyEvent
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SecondaryActionKeyTest {
    @Test
    fun menuAndShiftF10InvokeSecondaryActions() {
        assertTrue(isSecondaryActionKey(Key(KeyEvent.VK_CONTEXT_MENU), shift = false))
        assertTrue(isSecondaryActionKey(Key.Menu, shift = false))
        assertTrue(isSecondaryActionKey(Key.F10, shift = true))
        assertFalse(isSecondaryActionKey(Key.F10, shift = false))
        assertFalse(isSecondaryActionKey(Key.Enter, shift = true))
    }
}
