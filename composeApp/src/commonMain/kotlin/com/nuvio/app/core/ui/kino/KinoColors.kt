package com.nuvio.app.core.ui.kino

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.nuvio.app.core.ui.LocalNuvioDarkTheme
import com.nuvio.app.core.ui.NuvioColorTokens
import com.nuvio.app.core.ui.ThemeColorPalette
import com.nuvio.app.core.ui.contrastAgainst
import com.nuvio.app.core.ui.nuvio

private const val TextContrast = 4.5f
private const val DetailGroundAlpha = 0.89f
private const val SelectedAlpha = 0.18f
private val Ink = Color(0xFF0C0C0C)

@Immutable
data class KinoColors(
    val divider: Color,
    val controlBorder: Color,
    val hoverFill: Color,
    val pressedFill: Color,
    val selectedFill: Color,
    val focusRing: Color,
    val accentText: Color,
    val detailGround: Color,
)

val MaterialTheme.kino: KinoColors
    @Composable
    get() {
        val colors = nuvio.colors
        val darkTheme = LocalNuvioDarkTheme.current
        return remember(colors, darkTheme) { kinoColors(colors, darkTheme) }
    }

internal fun kinoColors(colors: NuvioColorTokens, darkTheme: Boolean): KinoColors = KinoColors(
    divider = if (darkTheme) Color(0xFF364236) else Color(0xFFC3CABB),
    controlBorder = if (darkTheme) Color(0xFF64795B) else Color(0xFF76826D),
    hoverFill = colors.textPrimary.copy(alpha = if (darkTheme) 0.10f else 0.08f),
    pressedFill = colors.textPrimary.copy(alpha = if (darkTheme) 0.16f else 0.14f),
    selectedFill = colors.accent.copy(alpha = SelectedAlpha),
    focusRing = colors.focusRing,
    accentText = if (darkTheme) colors.accent.lightenedForContrast(colors.surface, TextContrast) else colors.accent,
    detailGround = colors.background.asDetailGround(),
)

internal fun Color.asDetailGround(): Color = copy(alpha = DetailGroundAlpha)

internal fun readableOn(accent: Color): Color = when {
    Color.White.contrastAgainst(accent) >= TextContrast -> Color.White
    Ink.contrastAgainst(accent) >= TextContrast -> Ink
    else -> Color.Black
}

internal fun ThemeColorPalette.withReadableAccents(): ThemeColorPalette = copy(
    focusRing = focusRing.lightenedForContrast(backgroundCard, 3f),
    onSecondary = readableOn(secondary),
    onSecondaryVariant = readableOn(secondaryVariant),
)

internal fun Color.lightenedForContrast(background: Color, ratio: Float): Color {
    var step = 0
    var adjusted = this
    while (adjusted.contrastAgainst(background) < ratio && step < 20) {
        step++
        adjusted = lerp(this, Color.White, step * 0.05f)
    }
    return adjusted
}
