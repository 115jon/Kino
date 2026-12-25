package com.nuvio.app.core.ui.kino

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.isDesktopPlatform

internal enum class KinoWidthClass(val gutter: Dp, val heroMaxHeight: Float) {
    Compact(24.dp, 560f),
    Medium(32.dp, 560f),
    Wide(40.dp, 720f),
    Ultra(56.dp, 860f),
}

internal object KinoMeasure {
    val prose = 640.dp
    val facts = 640.dp
    val form = 880.dp
    val dialog = 460.dp
}

internal fun kinoWidthClass(widthDp: Float): KinoWidthClass = when {
    widthDp < 840f -> KinoWidthClass.Compact
    widthDp < 1440f -> KinoWidthClass.Medium
    widthDp < 2200f -> KinoWidthClass.Wide
    else -> KinoWidthClass.Ultra
}

internal fun kinoGutter(widthDp: Float): Dp = kinoWidthClass(widthDp).gutter

internal fun kinoHomeHeroHeight(widthDp: Float, viewportDp: Float): Dp =
    (viewportDp * 0.46f).coerceIn(320f, kinoWidthClass(widthDp).heroMaxHeight).dp

internal fun kinoDetailHeroMinHeight(viewportDp: Float): Dp =
    (viewportDp * 0.62f).coerceIn(400f, 640f).dp

internal fun kinoDetailColumnWidth(widthDp: Float, sidePaddingDp: Float): Dp =
    (widthDp * 0.52f).coerceIn(560f, KinoMeasure.prose.value + sidePaddingDp).dp

internal fun Modifier.kinoPrimaryButtonSize(): Modifier =
    if (isDesktopPlatform) {
        widthIn(min = 120.dp, max = 320.dp).height(44.dp)
    } else {
        fillMaxWidth().height(NuvioTokens.Space.s48 + NuvioTokens.Space.s4)
    }
