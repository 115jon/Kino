package com.nuvio.app.features.player

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class WindowsMpvSubtitleStyleTest {
    private fun property(style: SubtitleStyleState, name: String): String =
        mpvSubtitleStyleProperties(style).toMap().getValue(name)

    @Test
    fun maps_built_in_fonts_to_generic_families() {
        assertEquals("sans-serif", mpvSubtitleFontName("default"))
        assertEquals("monospace", mpvSubtitleFontName("mono"))
        assertEquals("sans-serif", mpvSubtitleFontName("custom-missing"))
    }

    @Test
    fun colors_the_shadow_only_when_it_is_enabled_without_a_background() {
        val shadow = SubtitleAppearance(shadowEnabled = true, shadowOpacity = 100, shadowSize = 4)
        val plain = SubtitleStyleState(backgroundColor = Color.Transparent)

        assertEquals("0", property(plain, "sub-shadow-offset"))
        assertEquals("4", property(plain.copy(appearance = shadow), "sub-shadow-offset"))
        assertEquals("#FF000000", property(plain.copy(appearance = shadow), "sub-back-color"))
        assertEquals("#FFFF0000", property(plain.copy(appearance = shadow, backgroundColor = Color.Red), "sub-back-color"))
    }
}
