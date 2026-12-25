package com.nuvio.app.core.ui.kino

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.isDesktopPlatform

private val RingWidth = 2.dp
private val RingRadius = 8.dp

internal data class KinoIndication(
    val hoverFill: Color,
    val pressedFill: Color,
    val ring: Color,
    val reducedMotion: Boolean,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        KinoIndicationNode(interactionSource, this)
}

private class KinoIndicationNode(
    source: InteractionSource,
    private val style: KinoIndication,
) : KinoInteractionNode(source) {
    override val reducedMotion: Boolean get() = style.reducedMotion

    override fun ContentDrawScope.draw() {
        drawContent()
        val press = pressAmount
        val hover = hoverAmount * (1f - press)
        if (hover > 0f) drawRect(style.hoverFill, alpha = hover)
        if (press > 0f) drawRect(style.pressedFill, alpha = press)
        if (showsFocus && style.ring != Color.Transparent) {
            val width = RingWidth.toPx()
            drawRoundRect(
                color = style.ring,
                topLeft = Offset(width / 2, width / 2),
                size = Size(size.width - width, size.height - width),
                cornerRadius = CornerRadius(RingRadius.toPx()),
                style = Stroke(width),
            )
        }
    }
}

@Composable
internal fun rememberKinoIndication(
    hoverFill: Color = MaterialTheme.kino.hoverFill,
    pressedFill: Color = MaterialTheme.kino.pressedFill,
    ring: Color = Color.Transparent,
): KinoIndication {
    val reducedMotion = LocalKinoReducedMotion.current
    return remember(hoverFill, pressedFill, ring, reducedMotion) {
        KinoIndication(hoverFill, pressedFill, ring, reducedMotion)
    }
}

@Composable
internal fun KinoInteractionProvider(content: @Composable () -> Unit) {
    if (!isDesktopPlatform) {
        content()
        return
    }
    CompositionLocalProvider(
        LocalIndication provides rememberKinoIndication(ring = MaterialTheme.kino.focusRing),
        content = content,
    )
}
