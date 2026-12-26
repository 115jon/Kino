package com.nuvio.app.core.ui.kino

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.nuvio.app.core.ui.AppTheme
import com.nuvio.app.core.ui.CustomThemeColors
import com.nuvio.app.core.ui.NuvioColorTokens
import com.nuvio.app.core.ui.contrastAgainst
import com.nuvio.app.core.ui.defaultNuvioThemeTokens
import com.nuvio.app.core.ui.resolveNuvioPalette
import com.nuvio.app.features.home.components.HeroTextScrimAlpha
import kotlin.test.Test
import kotlin.test.assertTrue

class KinoColorsTest {
    @Test
    fun everyDarkThemeHasReadableTextOnItsAccents() {
        AppTheme.entries.forEach { theme ->
            val palette = resolveNuvioPalette(theme, CustomThemeColors.Default, darkTheme = true)
            assertReadable(palette.onSecondary, palette.secondary, "$theme accent")
            assertReadable(palette.onSecondaryVariant, palette.secondaryVariant, "$theme variant")
        }
    }

    @Test
    fun focusRingsStandOutOnEverySurfaceEvenWithBlackAccents() {
        for (dark in listOf(true, false)) {
            for (rgb in listOf(0, 0x101010, 0x123456, 0x820046, 0xffffff)) {
                val palette = resolveNuvioPalette(AppTheme.CUSTOM, CustomThemeColors.solid(rgb), dark)
                val colors = defaultNuvioThemeTokens(palette, false, null, dark).colors
                for (ground in listOf(colors.background, colors.surface, colors.surfaceCard)) {
                    assertTrue(colors.focusRing.contrastAgainst(ground) >= 3f)
                    assertTrue(kinoColors(colors, dark).focusRing.contrastAgainst(ground) >= 3f)
                }
            }
        }
    }

    @Test
    fun anyCustomAccentGetsReadableText() {
        val steps = 0..255 step 15
        for (red in steps) for (green in steps) for (blue in steps) {
            val accent = Color(red, green, blue)
            assertReadable(readableOn(accent), accent, "$red,$green,$blue")
        }
    }

    @Test
    fun mutedTextStaysReadableOnTheDetailGroundOverAnyArtwork() {
        forEveryTheme { name, colors, dark ->
            val ground = kinoColors(colors, dark).detailGround
            listOf(Color.White, Color.Black).forEach { artwork ->
                assertReadable(colors.textMuted, ground.compositeOver(artwork), "$name over $artwork")
            }
        }
    }

    @Test
    fun heroSynopsisRemainsReadableAcrossTheTextColumn() {
        forEveryTheme { name, colors, _ ->
            val scrim = colors.background.copy(alpha = HeroTextScrimAlpha)
            for (artwork in listOf(Color.White, Color.Black)) {
                assertReadable(colors.textSecondary, scrim.compositeOver(artwork), "$name over $artwork")
            }
        }
    }

    @Test
    fun accentTextIsReadableOnSurfaces() {
        forEveryTheme { name, colors, dark ->
            assertReadable(kinoColors(colors, dark).accentText, colors.surface, name)
        }
    }

    private fun forEveryTheme(check: (String, NuvioColorTokens, Boolean) -> Unit) {
        listOf(true, false).forEach { dark ->
            AppTheme.entries.forEach { theme ->
                val palette = resolveNuvioPalette(theme, CustomThemeColors.Default, dark)
                val colors = defaultNuvioThemeTokens(palette, false, null, dark).colors
                check("$theme dark=$dark", colors, dark)
            }
        }
    }

    private fun assertReadable(text: Color, background: Color, name: String) {
        val contrast = text.contrastAgainst(background)
        assertTrue(contrast >= 4.5f, "$name contrast is $contrast")
    }
}
