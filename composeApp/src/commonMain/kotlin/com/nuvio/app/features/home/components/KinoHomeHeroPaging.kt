package com.nuvio.app.features.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.kino.KinoButtonSize
import com.nuvio.app.core.ui.kino.KinoIconButton
import com.nuvio.app.core.ui.nuvio
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.home_hero_next
import nuvio.composeapp.generated.resources.home_hero_position
import nuvio.composeapp.generated.resources.home_hero_previous
import org.jetbrains.compose.resources.stringResource

internal fun nextHeroIndex(index: Int, count: Int): Int =
    if (count <= 0) 0 else (index + 1).mod(count)

internal fun previousHeroIndex(index: Int, count: Int): Int =
    if (count <= 0) 0 else (index - 1).mod(count)

internal fun resolveHeroIndex(keys: List<String>, savedIndex: Int, savedKey: String?): Int {
    if (savedKey == null || keys.isEmpty()) return 0
    if (keys.getOrNull(savedIndex) == savedKey) return savedIndex
    val found = keys.indexOf(savedKey)
    return if (found >= 0) found else savedIndex.coerceIn(0, keys.lastIndex)
}

internal fun shouldHeroAutoAdvance(
    count: Int,
    hovered: Boolean,
    focused: Boolean,
    manuallyPaged: Boolean,
    reducedMotion: Boolean,
): Boolean = count > 1 && !hovered && !focused && !manuallyPaged && !reducedMotion

@Composable
internal fun KinoHeroPager(
    position: Int,
    count: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KinoIconButton(
            icon = rememberVectorPainter(Icons.AutoMirrored.Rounded.KeyboardArrowLeft),
            contentDescription = stringResource(Res.string.home_hero_previous),
            onClick = onPrevious,
            size = KinoButtonSize.Large,
        )
        Text(
            text = stringResource(Res.string.home_hero_position, position, count),
            modifier = Modifier.width(56.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.nuvio.colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        KinoIconButton(
            icon = rememberVectorPainter(Icons.AutoMirrored.Rounded.KeyboardArrowRight),
            contentDescription = stringResource(Res.string.home_hero_next),
            onClick = onNext,
            size = KinoButtonSize.Large,
        )
    }
}
