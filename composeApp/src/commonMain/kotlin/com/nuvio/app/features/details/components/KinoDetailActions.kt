package com.nuvio.app.features.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.AppIconResource
import com.nuvio.app.core.ui.appIconPainter
import com.nuvio.app.core.ui.kino.KinoButton
import com.nuvio.app.core.ui.kino.KinoButtonSize
import com.nuvio.app.core.ui.kino.KinoButtonStyle
import com.nuvio.app.core.ui.kino.KinoIconButton
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_saved
import nuvio.composeapp.generated.resources.hero_add_to_library
import nuvio.composeapp.generated.resources.hero_mark_unwatched
import nuvio.composeapp.generated.resources.hero_mark_watched
import nuvio.composeapp.generated.resources.playback_unavailable
import nuvio.composeapp.generated.resources.random_episode_title
import nuvio.composeapp.generated.resources.shuffle_stop
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun KinoDetailActions(
    playLabel: String,
    playEnabled: Boolean,
    isSaved: Boolean,
    isWatched: Boolean,
    shuffleEnabled: Boolean,
    onPlayClick: () -> Unit,
    onPlayLongClick: (() -> Unit)?,
    onShuffleClick: (() -> Unit)?,
    onWatchedClick: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveLongClick: (() -> Unit)?,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KinoButton(
            label = if (playEnabled) playLabel else stringResource(Res.string.playback_unavailable),
            onClick = onPlayClick,
            style = KinoButtonStyle.Primary,
            size = KinoButtonSize.Large,
            enabled = playEnabled,
            leading = appIconPainter(AppIconResource.PlayerPlay),
            onSecondaryClick = onPlayLongClick,
        )
        KinoButton(
            label = stringResource(if (isSaved) Res.string.action_saved else Res.string.hero_add_to_library),
            onClick = onSaveClick,
            size = KinoButtonSize.Large,
            leading = rememberVectorPainter(if (isSaved) Icons.Default.Check else Icons.Default.Add),
            onSecondaryClick = onSaveLongClick,
        )
        KinoIconButton(
            icon = rememberVectorPainter(
                if (isWatched) Icons.Default.CheckCircle else Icons.Default.CheckCircleOutline,
            ),
            contentDescription = stringResource(
                if (isWatched) Res.string.hero_mark_unwatched else Res.string.hero_mark_watched,
            ),
            onClick = onWatchedClick,
            size = KinoButtonSize.Large,
            checked = isWatched,
        )
        if (onShuffleClick != null) {
            KinoIconButton(
                icon = rememberVectorPainter(Icons.Default.Shuffle),
                contentDescription = stringResource(
                    if (shuffleEnabled) Res.string.shuffle_stop else Res.string.random_episode_title,
                ),
                onClick = onShuffleClick,
                size = KinoButtonSize.Large,
                checked = shuffleEnabled,
            )
        }
    }
}
