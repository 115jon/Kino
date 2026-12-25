package com.nuvio.app.core.ui.kino

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.isDesktopPlatform
import com.nuvio.app.core.ui.nuvio

private const val PosterHoverAlpha = 0.85f
private const val PosterPressAlpha = 0.20f

private data class KinoOutlineStyle(
    val cornerRadius: Dp,
    val hover: Color,
    val press: Color,
    val ring: Color,
    val ringWidth: Dp,
    val reducedMotion: Boolean,
)

private data class KinoOutlineElement(
    val source: InteractionSource,
    val style: KinoOutlineStyle,
    val visible: () -> Boolean,
) : ModifierNodeElement<KinoOutlineNode>() {
    override fun create() = KinoOutlineNode(source, style, visible)

    override fun update(node: KinoOutlineNode) = node.update(source, style, visible)

    override fun InspectorInfo.inspectableProperties() {
        name = "kinoOutline"
    }
}

private class KinoOutlineNode(
    source: InteractionSource,
    private var style: KinoOutlineStyle,
    private var visible: () -> Boolean,
) : KinoInteractionNode(source) {
    override val reducedMotion: Boolean get() = style.reducedMotion

    fun update(source: InteractionSource, style: KinoOutlineStyle, visible: () -> Boolean) {
        this.style = style
        this.visible = visible
        updateSource(source)
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (!visible()) return
        if (pressAmount > 0f && style.press.alpha > 0f) {
            drawRoundRect(style.press, cornerRadius = CornerRadius(style.cornerRadius.toPx()), alpha = pressAmount)
        }
        if (showsFocus) {
            drawOutside(style.ring, gap = 2.dp, width = style.ringWidth, alpha = 1f)
        } else if (hoverAmount > 0f && style.hover.alpha > 0f) {
            drawOutside(style.hover, gap = 0.dp, width = 2.dp, alpha = hoverAmount)
        }
    }

    private fun DrawScope.drawOutside(color: Color, gap: Dp, width: Dp, alpha: Float) {
        val outset = gap.toPx() + width.toPx() / 2
        drawRoundRect(
            color = color,
            topLeft = Offset(-outset, -outset),
            size = Size(size.width + outset * 2, size.height + outset * 2),
            cornerRadius = CornerRadius(style.cornerRadius.toPx() + outset),
            style = Stroke(width.toPx()),
            alpha = alpha,
        )
    }
}

@Composable
internal fun Modifier.kinoPosterStates(
    interactionSource: InteractionSource?,
    cornerRadius: Dp,
    visible: () -> Boolean,
): Modifier {
    if (interactionSource == null) return this
    val style = KinoOutlineStyle(
        cornerRadius = cornerRadius,
        hover = MaterialTheme.nuvio.colors.textPrimary.copy(alpha = PosterHoverAlpha),
        press = Color.Black.copy(alpha = PosterPressAlpha),
        ring = MaterialTheme.kino.focusRing,
        ringWidth = 3.dp,
        reducedMotion = LocalKinoReducedMotion.current,
    )
    return this then KinoOutlineElement(interactionSource, style, visible)
}

private val AlwaysVisible = { true }

@Composable
internal fun Modifier.kinoFocusRing(interactionSource: InteractionSource, cornerRadius: Dp): Modifier {
    val style = KinoOutlineStyle(
        cornerRadius = cornerRadius,
        hover = Color.Transparent,
        press = Color.Transparent,
        ring = MaterialTheme.kino.focusRing,
        ringWidth = 2.dp,
        reducedMotion = LocalKinoReducedMotion.current,
    )
    return this then KinoOutlineElement(interactionSource, style, AlwaysVisible)
}

internal fun Modifier.kinoHandCursor(enabled: Boolean = true): Modifier =
    if (isDesktopPlatform && enabled) pointerHoverIcon(PointerIcon.Hand) else this
