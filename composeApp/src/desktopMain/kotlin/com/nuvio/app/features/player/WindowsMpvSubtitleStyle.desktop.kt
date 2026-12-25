package com.nuvio.app.features.player

import androidx.compose.ui.graphics.Color
import java.awt.Font
import java.util.Locale

internal fun mpvSubtitleStyleProperties(style: SubtitleStyleState): List<Pair<String, String>> = listOf(
    "sub-ass-override" to style.toMpvOverrideMode(),
    "sub-color" to style.textColor.toMpvArgbColor(),
    "sub-back-color" to style.mpvBackColor().toMpvArgbColor(),
    "sub-outline-color" to style.outlineColor.toMpvArgbColor(),
    "sub-border-style" to style.toMpvBorderStyle(),
    "sub-outline-size" to style.toMpvOutlineSize(),
    "sub-font-size" to style.fontSizeSp.toString(),
    "sub-bold" to if (style.bold) "yes" else "no",
    "sub-pos" to style.toMpvPosition(),
    "sub-font" to mpvSubtitleFontName(style.appearance.fontId),
    "sub-shadow-offset" to (if (style.appearance.shadowEnabled) style.appearance.shadowSize else 0).toString(),
)

private fun SubtitleStyleState.mpvBackColor(): Color =
    if (appearance.shadowEnabled && backgroundColor.alpha <= 0f) {
        Color.Black.copy(alpha = appearance.shadowOpacity / 100f)
    } else {
        backgroundColor
    }

internal fun mpvSubtitleFontName(fontId: String): String = when (fontId) {
    "serif" -> "serif"
    "mono" -> "monospace"
    "default", "sans" -> "sans-serif"
    else -> customFontFamily(fontId) ?: "sans-serif"
}

private fun customFontFamily(fontId: String): String? = runCatching {
    Font.createFont(Font.TRUETYPE_FONT, SubtitleFontStorage.file(fontId).toFile()).getFamily(Locale.ROOT)
}.getOrNull()

internal fun applyWindowsMpvSubtitleStyle(client: MpvClient, style: SubtitleStyleState) {
    desktopPlayerTrace(
        "applying subtitle style text=${style.textColor.toMpvArgbColor()} " +
            "background=${style.backgroundColor.toMpvArgbColor()} " +
            "outline=${style.outlineColor.toMpvArgbColor()} " +
            "outlineSize=${style.toMpvOutlineSize()} fontSize=${style.fontSizeSp} " +
            "bold=${style.bold} position=${style.toMpvPosition()} override=${style.toMpvOverrideMode()}"
    )
    mpvSubtitleStyleProperties(style).forEach { (name, value) ->
        val result = client.setProperty(name, value)
        if (result < 0) {
            desktopPlayerTrace("subtitle style property rejected name=$name value=$value result=$result")
        }
    }
}
