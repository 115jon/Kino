package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import java.text.DecimalFormatSymbols
import java.util.Locale

internal actual fun decimalSeparatorFor(languageTag: String): Char =
    DecimalFormatSymbols.getInstance(Locale.forLanguageTag(languageTag)).decimalSeparator

internal actual fun fixSubtitleSyncCuesForDisplay(cues: List<SubtitleSyncCue>): List<SubtitleSyncCue> = cues

@Composable
internal actual fun rememberAudioOutputKey(enabled: Boolean): String? = null
