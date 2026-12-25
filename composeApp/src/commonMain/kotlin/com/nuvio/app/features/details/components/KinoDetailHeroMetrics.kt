package com.nuvio.app.features.details.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.isDesktopPlatform
import com.nuvio.app.core.ui.kino.KinoType
import com.nuvio.app.core.ui.kino.kinoDetailColumnWidth
import com.nuvio.app.core.ui.kino.kinoDetailHeroMinHeight

internal object KinoDetailHeroMetrics {
    val sectionGap: Dp = if (isDesktopPlatform) 32.dp else 20.dp

    @Composable
    fun minHeight(upstream: Dp): Dp {
        if (!isDesktopPlatform) return upstream
        val windowHeightPx = LocalWindowInfo.current.containerSize.height
        val windowHeight = with(LocalDensity.current) { windowHeightPx.toDp() }
        return kinoDetailHeroMinHeight(windowHeight.value)
    }

    @Composable
    fun columnWidth(upstream: Dp, sidePadding: Dp): Dp {
        if (!isDesktopPlatform) return upstream
        val windowWidthPx = LocalWindowInfo.current.containerSize.width
        val windowWidth = with(LocalDensity.current) { windowWidthPx.toDp() }
        return kinoDetailColumnWidth(windowWidth.value, sidePadding.value)
    }

    fun topInset(upstream: Dp): Dp = if (isDesktopPlatform) 72.dp else upstream

    fun bottomInset(upstream: Dp): Dp = if (isDesktopPlatform) 24.dp else upstream

    fun logoWidth(upstream: Dp): Dp = if (isDesktopPlatform) 480.dp else upstream

    fun logoHeight(upstream: Dp): Dp = if (isDesktopPlatform) 96.dp else upstream

    fun logoAlignment(upstream: Alignment): Alignment = if (isDesktopPlatform) Alignment.BottomStart else upstream

    fun synopsisLines(upstream: Int): Int = if (isDesktopPlatform) 3 else upstream

    @Composable
    fun synopsisStyle(): TextStyle? = if (isDesktopPlatform) KinoType.prose else null
}
