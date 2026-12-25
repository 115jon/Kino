package com.nuvio.app.core.ui.kino

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioSecondaryClick

private val ControlRadius = 8.dp
private val ControlShape = RoundedCornerShape(ControlRadius)

enum class KinoButtonStyle { Primary, Secondary, Quiet }

enum class KinoButtonSize(
    internal val height: Dp,
    internal val sidePadding: Dp,
    internal val minWidth: Dp,
    internal val icon: Dp,
) {
    Large(44.dp, 20.dp, 120.dp, 20.dp),
    Default(40.dp, 16.dp, 88.dp, 20.dp),
    Compact(32.dp, 12.dp, 32.dp, 18.dp),
}

private data class KinoControlColors(
    val container: Color,
    val content: Color,
    val border: Color,
    val hover: Color,
    val press: Color,
)

@Composable
fun KinoButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KinoButtonStyle = KinoButtonStyle.Secondary,
    size: KinoButtonSize = KinoButtonSize.Default,
    enabled: Boolean = true,
    leading: Painter? = null,
    onSecondaryClick: (() -> Unit)? = null,
) {
    val colors = controlColors(style, enabled)
    KinoControl(
        onClick = onClick,
        modifier = modifier.height(size.height).widthIn(min = size.minWidth, max = 320.dp),
        colors = colors,
        enabled = enabled,
        role = Role.Button,
        sidePadding = size.sidePadding,
        onSecondaryClick = onSecondaryClick,
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, modifier = Modifier.size(size.icon), tint = colors.content)
        }
        Text(
            text = label,
            color = colors.content,
            style = if (size == KinoButtonSize.Large) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.labelLarge
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun KinoIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: KinoButtonSize = KinoButtonSize.Default,
    enabled: Boolean = true,
    checked: Boolean? = null,
    onSecondaryClick: (() -> Unit)? = null,
) {
    val resting = controlColors(KinoButtonStyle.Secondary, enabled)
    val colors = if (checked == true && enabled) {
        resting.copy(container = MaterialTheme.kino.selectedFill, content = MaterialTheme.kino.accentText)
    } else {
        resting
    }
    val toggle = checked?.let { value ->
        Modifier.semantics { toggleableState = ToggleableState(value) }
    } ?: Modifier
    KinoControl(
        onClick = onClick,
        modifier = modifier.size(size.height).then(toggle),
        colors = colors,
        enabled = enabled,
        role = if (checked == null) Role.Button else Role.Checkbox,
        sidePadding = 0.dp,
        onSecondaryClick = onSecondaryClick,
    ) {
        Icon(icon, contentDescription, modifier = Modifier.size(size.icon), tint = colors.content)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KinoControl(
    onClick: () -> Unit,
    modifier: Modifier,
    colors: KinoControlColors,
    enabled: Boolean,
    role: Role,
    sidePadding: Dp,
    onSecondaryClick: (() -> Unit)?,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val secondaryClick = onSecondaryClick.takeIf { enabled }
    Row(
        modifier = modifier
            .kinoFocusRing(interactionSource, ControlRadius)
            .clip(ControlShape)
            .background(colors.container)
            .border(1.dp, colors.border, ControlShape)
            .kinoHandCursor(enabled)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = rememberKinoIndication(colors.hover, colors.press),
                enabled = enabled,
                role = role,
                onLongClick = secondaryClick,
                onClick = onClick,
            )
            .nuvioSecondaryClick(secondaryClick)
            .padding(horizontal = sidePadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun controlColors(style: KinoButtonStyle, enabled: Boolean): KinoControlColors {
    val tokens = MaterialTheme.nuvio.colors
    val kino = MaterialTheme.kino
    val quiet = style == KinoButtonStyle.Quiet
    if (!enabled) {
        return KinoControlColors(
            container = if (quiet) Color.Transparent else tokens.surfaceCard,
            content = tokens.textMuted,
            border = Color.Transparent,
            hover = Color.Transparent,
            press = Color.Transparent,
        )
    }
    return when (style) {
        KinoButtonStyle.Primary -> KinoControlColors(
            container = tokens.accent,
            content = tokens.onAccent,
            border = Color.Transparent,
            hover = tokens.onAccent.copy(alpha = 0.10f),
            press = tokens.onAccent.copy(alpha = 0.16f),
        )
        KinoButtonStyle.Secondary -> KinoControlColors(
            container = tokens.surfaceCard,
            content = tokens.textPrimary,
            border = kino.controlBorder,
            hover = kino.hoverFill,
            press = kino.pressedFill,
        )
        KinoButtonStyle.Quiet -> KinoControlColors(
            container = Color.Transparent,
            content = tokens.textSecondary,
            border = Color.Transparent,
            hover = kino.hoverFill,
            press = kino.pressedFill,
        )
    }
}
