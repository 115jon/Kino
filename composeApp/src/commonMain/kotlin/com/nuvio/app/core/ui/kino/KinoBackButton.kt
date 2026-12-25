package com.nuvio.app.core.ui.kino

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.isDesktopPlatform
import com.nuvio.app.core.ui.nuvio

private const val BackDiscAlpha = 0.8f

internal object KinoBackButtonDefaults {
    val startPadding: Dp = if (isDesktopPlatform) 40.dp else 12.dp

    val topPadding: Dp = if (isDesktopPlatform) 24.dp else 8.dp

    @Composable
    fun overArtworkColor(): Color =
        if (isDesktopPlatform) MaterialTheme.nuvio.colors.surface.copy(alpha = BackDiscAlpha) else Color.Transparent
}

@Composable
internal fun Modifier.kinoRoundAction(
    shape: Shape,
    size: Dp,
    containerColor: Color,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    return kinoFocusRing(interactionSource, size / 2)
        .clip(shape)
        .background(containerColor)
        .kinoHandCursor()
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick,
        )
}
